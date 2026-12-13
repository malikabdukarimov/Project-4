import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import processing.core.PImage;

public class LavaCreature extends Movable{

    public LavaCreature(String id, Point position, List<PImage> images, double actionPeriod, double animationPeriod){

        super(id, position, images, actionPeriod, animationPeriod);

    }

    //Chooses A Random Open Tile And Moves There
    @Override
    public void executeActivity(WorldModel world, ImageStore imageStore, EventScheduler scheduler){

        Point current = getPosition();

        List<Point> choices = new ArrayList<>(List.of(new Point(current.x + 1, current.y),
                new Point(current.x - 1, current.y),
                new Point(current.x, current.y + 1),
                new Point(current.x, current.y - 1)));

        //Puts The 4 Directions In A Random Order
        Collections.shuffle(choices);

        for(Point next : choices){

            //Move Only If The Tile Is In Bounds Not Used
            if(world.withinBounds(next) && !world.isOccupied(next)){

                world.moveEntity(scheduler, this, next);
                break;
            }
        }

        //Schedules The Creature's Next Movements
        scheduler.scheduleEvent(this, new Activity(this, world, imageStore), getActionPeriod());
    }

    //Moves Around Nothing Direct
    @Override
    public boolean moveTo(WorldModel world, Entity target, EventScheduler scheduler){
        return false;
    }
}
