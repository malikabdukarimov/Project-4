import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

import processing.core.*;

public final class VirtualWorld extends PApplet {
    private static String[] ARGS;

    public static final int VIEW_WIDTH = 640;
    public static final int VIEW_HEIGHT = 480;
    public static final int TILE_WIDTH = 32;
    public static final int TILE_HEIGHT = 32;

    public static final int VIEW_COLS = VIEW_WIDTH / TILE_WIDTH;
    public static final int VIEW_ROWS = VIEW_HEIGHT / TILE_HEIGHT;

    public static final String IMAGE_LIST_FILE_NAME = "imagelist";
    public static final String DEFAULT_IMAGE_NAME = "background_default";
    public static final int DEFAULT_IMAGE_COLOR = 0x808080;

    public static final String FAST_FLAG = "-fast";
    public static final String FASTER_FLAG = "-faster";
    public static final String FASTEST_FLAG = "-fastest";
    public static final double FAST_SCALE = 0.5;
    public static final double FASTER_SCALE = 0.25;
    public static final double FASTEST_SCALE = 0.10;

    public String loadFile = "world.sav";
    public long startTimeMillis = 0;
    public double timeScale = 1.0;

    private  ImageStore imageStore;
    private  WorldModel world;
    private  WorldView view;
    private  EventScheduler scheduler;

    //Adds The Lava Event Area
    private int lavaCreatureCount;
    private List<PImage> lavaBackgroundImages;
    private List<PImage> lavaCreatureImages;

    public void settings() {
        size(VIEW_WIDTH, VIEW_HEIGHT);
    }

    /*
       Processing entry point for "sketch" setup.
    */
    public void setup() {
        parseCommandLine(ARGS);
        loadImages(IMAGE_LIST_FILE_NAME);
        lavaBackgroundImages = LavaArt.background();
        lavaCreatureImages = LavaArt.creature();
        loadWorld(loadFile, this.imageStore);

        this.view = new WorldView(VIEW_ROWS, VIEW_COLS, this, world, TILE_WIDTH, TILE_HEIGHT);
        this.scheduler = new EventScheduler();
        this.startTimeMillis = System.currentTimeMillis();
        this.scheduleActions(world, scheduler, imageStore);
    }

    public void draw() {
        double appTime = (System.currentTimeMillis() - startTimeMillis) * 0.001;
        double frameTime = (appTime - scheduler.getCurrentTime())/timeScale;
        this.update(frameTime);
        view.drawViewport();
    }

    public void update(double frameTime){
        scheduler.updateOnTime(frameTime);
    }

    // Just for debugging and for P5
    // Be sure to refactor this method as appropriate
    @Override
    public void mousePressed() {
        Point center = mouseToPoint();

        if(world.withinBounds(center)){
            createLavaEvent(center);
        }
    }

    public void scheduleActions(WorldModel world, EventScheduler scheduler, ImageStore imageStore) {
        for (Entity entity : world.getEntities()) {
            if (entity instanceof Animatable) {
                ((Animatable) entity).scheduleActions(scheduler, world, imageStore);
            } else if (entity instanceof Active) {
                ((Active) entity).scheduleActions(scheduler, world, imageStore);
            }
        }
    }

    private Point mouseToPoint() {
        return view.getViewport().viewportToWorld(mouseX / TILE_WIDTH, mouseY / TILE_HEIGHT);
    }

    public void keyPressed() {
        if (key == CODED) {
            int dx = 0;
            int dy = 0;

            switch (keyCode) {
                case UP -> dy -= 1;
                case DOWN -> dy += 1;
                case LEFT -> dx -= 1;
                case RIGHT -> dx += 1;
            }
            view.shiftView(dx, dy);
        }
    }

    public static Background createDefaultBackground(ImageStore imageStore) {
        return new Background(DEFAULT_IMAGE_NAME, imageStore.getImageList(DEFAULT_IMAGE_NAME));
    }

    public static PImage createImageColored(int width, int height, int color) {
        PImage img = new PImage(width, height, RGB);
        img.loadPixels();
        Arrays.fill(img.pixels, color);
        img.updatePixels();
        return img;
    }

    public void loadImages(String filename) {
        this.imageStore = new ImageStore(createImageColored(TILE_WIDTH, TILE_HEIGHT, DEFAULT_IMAGE_COLOR));
        try {
            Scanner in = new Scanner(new File(filename));
            WorldModel.loadImages(in, imageStore,this);
        } catch (FileNotFoundException e) {
            System.err.println(e.getMessage());
        }
    }

    public void loadWorld(String file, ImageStore imageStore) {
        this.world = new WorldModel();
        try {
            Scanner in = new Scanner(new File(file));
            world.load(in, imageStore, createDefaultBackground(imageStore));
        } catch (FileNotFoundException e) {
            Scanner in = new Scanner(file);
            world.load(in, imageStore, createDefaultBackground(imageStore));
        }
    }

    public void parseCommandLine(String[] args) {
        for (String arg : args) {
            switch (arg) {
                case FAST_FLAG -> timeScale = Math.min(FAST_SCALE, timeScale);
                case FASTER_FLAG -> timeScale = Math.min(FASTER_SCALE, timeScale);
                case FASTEST_FLAG -> timeScale = Math.min(FASTEST_SCALE, timeScale);
                default -> loadFile = arg;
            }
        }
    }

    public static void main(String[] args) {
        VirtualWorld.ARGS = args;
        PApplet.main(VirtualWorld.class);
    }

    public static List<String> headlessMain(String[] args, double lifetime){
        VirtualWorld.ARGS = args;

        VirtualWorld virtualWorld = new VirtualWorld();
        virtualWorld.setup();
        virtualWorld.update(lifetime);

        return virtualWorld.world.log();
    }

    //Changes Tiles To Lava And Creates Lava Creatures
    private void createLavaEvent(Point center){

        //Event Cannot Affect More Than 1/2 The World
        int limit = (world.getNumRows() * world.getNumCols() / 2);
        List<Point> area = new ArrayList<>();

        //Start With Tile That Was Clicked
        area.add(center);

        //Add Surrounding Tiles in Lava Area
        for(int dy = -1; dy <= 1; dy++){

            for(int dx = -1; dx <= 1; dx++){

                Point p = new Point(center.x + dx, center.y + dy);

                //Center Already Added. Only Adds Positions Inside World
                if((dx != 0 || dy != 0) && world.withinBounds(p)){
                    area.add(p);
                }
            }
        }
        int count = Math.min(limit, area.size());

        //Changes The Background Of Selected Tiles
        for(int i = 0; i < count; i++){

            world.setBackgroundCell(area.get(i), new Background("lava", lavaBackgroundImages));
        }

        if(count == 0){
            return;
        }

        Point spawn = null;

        //Looks For An Open Tile In Lava Event
        for(int i = 0; i < count && spawn == null; i++){

            if(!world.isOccupied(area.get(i))){
                spawn = area.get(i);
            }
        }

        //If The Area Is Full Then Search Rest Of The World
        for(int y = 0; y < world.getNumRows() && spawn == null; y++){

            for(int x = 0; x < world.getNumCols() && spawn == null; x++){

                Point p = new Point(x, y);

                if(!world.isOccupied(p)){
                    spawn = p;
                }
            }
        }

        //If Every Tile Is Occupied Then Remove The Entity At The Clicked Position In Order To Make Room
        if(spawn == null){

            spawn = center;
            world.removeEntity(scheduler, world.getOccupant(spawn).orElseThrow());
        }

        //Creates Lava Creature Where 0.5 is Time Movement and 0.2 Is Animation Frames
        LavaCreature creature = new LavaCreature("lava" + (++lavaCreatureCount), spawn, lavaCreatureImages, 0.5, 0.2);
        world.addEntity(creature);
        creature.scheduleActions(scheduler, world, imageStore);
    }
}
