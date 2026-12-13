import java.util.ArrayList;
import java.util.List;

import processing.core.PConstants;
import processing.core.PImage;

public class LavaArt {

    private LavaArt() {
    }

    //Create lava background image
    public static List<PImage> background() {

        PImage image = new PImage(32, 32, processing.core.PConstants.ARGB);
        image.loadPixels();

        for (int y = 0; y < 32; y++) {

            for (int x = 0; x < 32; x++) {

                //Add yello/orange marks to the lava background
                if((x * 7 + y * 11) % 37 == 0){

                    image.pixels[y * 32 + x] = 0xffffd43b; //Yellow color

                } else if((x * 3 + y * 5) % 11 == 0) {

                    image.pixels[y * 32 + x] = 0xffff7b00; //Orange color

                } else {
                    image.pixels[y * 32 + x] = 0xffcc2600; //Red color
                }
            }
        }

        image.updatePixels();
        return List.of(image);
    }

    //Creates two animation frames for lava creature
    public static List<PImage> creature() {

        List<PImage> frames = new ArrayList<>();

        for (int frame = 0; frame < 2; frame++) {

            PImage image = new PImage(32, 32, PConstants.ARGB);
            image.loadPixels();

            for (int y = 0; y < 32; y++) {

                for (int x = 0; x < 32; x++) {

                    int dx = x - 16;
                    int dy = y - 16;

                    //Transparent Background
                    int color = 0x00000000;

                    //Draw The Round Body
                    if (dx * dx + dy * dy <= 100) {

                        if(frame == 0){

                            color = 0xffff5700; //Orange/Red Color

                        } else {

                            color = 0xffffa500; //Orange Color
                        }
                    }

                    //Draws Two Dark Eyes
                    if (((dx == -4 || dx == -3) || (dx == 3 || dx == 4)) && dy == -2) {

                        color = 0xff3b1000;
                    }
                    image.pixels[y * 32 + x] = color;
                }
            }
            image.updatePixels();
            frames.add(image);
        }
        return frames;
    }
}
