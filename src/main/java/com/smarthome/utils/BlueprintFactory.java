package com.smarthome.utils;

import com.smarthome.models.*;

/**
 * Factory class that creates predefined blueprint layouts (F2, F3, F4, Villa).
 */
public class BlueprintFactory {

    /**
     * F2 Blueprint — 2 bedroom apartment
     * Canvas: 800 x 600
     */
    public static Blueprint createF2() {
        Blueprint bp = new Blueprint("F2 Apartment", Blueprint.BlueprintType.F2, 800, 600);

        // Outer walls
        bp.addWall(new Wall(50, 50, 750, 50));    // top
        bp.addWall(new Wall(750, 50, 750, 550));  // right
        bp.addWall(new Wall(750, 550, 50, 550));  // bottom
        bp.addWall(new Wall(50, 550, 50, 50));    // left

        // Interior dividers
        bp.addWall(new Wall(400, 50, 400, 350));  // center vertical
        bp.addWall(new Wall(50, 350, 750, 350));  // horizontal split

        // Rooms
        Room bedroom1 = new Room(55, 55, 340, 290, Room.RoomType.BEDROOM);
        bedroom1.setLabel("Bedroom 1");
        bp.addRoom(bedroom1);

        Room bedroom2 = new Room(405, 55, 340, 290, Room.RoomType.BEDROOM);
        bedroom2.setLabel("Bedroom 2");
        bp.addRoom(bedroom2);

        Room livingRoom = new Room(55, 355, 400, 190, Room.RoomType.LIVING_ROOM);
        bp.addRoom(livingRoom);

        Room kitchen = new Room(460, 355, 285, 100, Room.RoomType.KITCHEN);
        bp.addRoom(kitchen);

        Room bathroom = new Room(460, 458, 285, 87, Room.RoomType.BATHROOM);
        bp.addRoom(bathroom);

        // Doors
        bp.addDoor(new Door(230, 348));   // bedroom1 to hall
        bp.addDoor(new Door(530, 348));   // bedroom2 to hall
        bp.addDoor(new Door(460, 410));   // kitchen

        // Windows
        bp.addWindow(new Window(100, 50));
        bp.addWindow(new Window(200, 50));
        bp.addWindow(new Window(480, 50));
        bp.addWindow(new Window(600, 50));
        bp.addWindow(new Window(50, 430));
        bp.addWindow(new Window(750, 180));

        // Sensors
        bp.addSensor(new Sensor(90, 90, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(450, 90, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(90, 420, Sensor.SensorType.TEMPERATURE));
        bp.addSensor(new Sensor(480, 380, Sensor.SensorType.SMOKE));
        bp.addSensor(new Sensor(680, 90, Sensor.SensorType.SECURITY));

        return bp;
    }

    /**
     * F3 Blueprint — 3 bedroom apartment
     */
    public static Blueprint createF3() {
        Blueprint bp = new Blueprint("F3 Apartment", Blueprint.BlueprintType.F3, 900, 650);

        // Outer walls
        bp.addWall(new Wall(50, 50, 850, 50));
        bp.addWall(new Wall(850, 50, 850, 600));
        bp.addWall(new Wall(850, 600, 50, 600));
        bp.addWall(new Wall(50, 600, 50, 50));

        // Interior walls
        bp.addWall(new Wall(350, 50, 350, 380));
        bp.addWall(new Wall(600, 50, 600, 380));
        bp.addWall(new Wall(50, 380, 850, 380));
        bp.addWall(new Wall(500, 380, 500, 600));

        // Rooms
        Room bed1 = new Room(55, 55, 290, 320, Room.RoomType.BEDROOM);
        bed1.setLabel("Bedroom 1");
        bp.addRoom(bed1);

        Room bed2 = new Room(355, 55, 240, 320, Room.RoomType.BEDROOM);
        bed2.setLabel("Bedroom 2");
        bp.addRoom(bed2);

        Room bed3 = new Room(605, 55, 240, 320, Room.RoomType.BEDROOM);
        bed3.setLabel("Bedroom 3");
        bp.addRoom(bed3);

        Room living = new Room(55, 385, 440, 210, Room.RoomType.LIVING_ROOM);
        bp.addRoom(living);

        Room kitchen = new Room(505, 385, 340, 110, Room.RoomType.KITCHEN);
        bp.addRoom(kitchen);

        Room bath = new Room(505, 498, 340, 97, Room.RoomType.BATHROOM);
        bp.addRoom(bath);

        // Doors
        bp.addDoor(new Door(180, 378));
        bp.addDoor(new Door(450, 378));
        bp.addDoor(new Door(690, 378));
        bp.addDoor(new Door(505, 440));

        // Windows
        bp.addWindow(new Window(100, 50));
        bp.addWindow(new Window(400, 50));
        bp.addWindow(new Window(650, 50));
        bp.addWindow(new Window(50, 480));
        bp.addWindow(new Window(850, 200));

        // Sensors
        bp.addSensor(new Sensor(90, 90, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(395, 90, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(640, 90, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(90, 450, Sensor.SensorType.TEMPERATURE));
        bp.addSensor(new Sensor(550, 410, Sensor.SensorType.SMOKE));
        bp.addSensor(new Sensor(780, 90, Sensor.SensorType.SECURITY));

        return bp;
    }

    /**
     * F4 Blueprint — 4 bedroom house
     */
    public static Blueprint createF4() {
        Blueprint bp = new Blueprint("F4 House", Blueprint.BlueprintType.F4, 1000, 700);

        // Outer walls
        bp.addWall(new Wall(50, 50, 950, 50));
        bp.addWall(new Wall(950, 50, 950, 650));
        bp.addWall(new Wall(950, 650, 50, 650));
        bp.addWall(new Wall(50, 650, 50, 50));

        // Interior
        bp.addWall(new Wall(500, 50, 500, 420));
        bp.addWall(new Wall(50, 420, 950, 420));
        bp.addWall(new Wall(280, 50, 280, 420));
        bp.addWall(new Wall(720, 50, 720, 420));
        bp.addWall(new Wall(380, 420, 380, 650));

        // Rooms
        Room bed1 = new Room(55, 55, 220, 360, Room.RoomType.BEDROOM);
        bed1.setLabel("Bedroom 1");

        Room bed2 = new Room(285, 55, 210, 360, Room.RoomType.BEDROOM);
        bed2.setLabel("Bedroom 2");

        Room bed3 = new Room(505, 55, 210, 360, Room.RoomType.BEDROOM);
        bed3.setLabel("Bedroom 3");

        Room bed4 = new Room(725, 55, 220, 360, Room.RoomType.BEDROOM);
        bed4.setLabel("Bedroom 4");

        Room living = new Room(55, 425, 320, 220, Room.RoomType.LIVING_ROOM);
        Room dining = new Room(385, 425, 260, 220, Room.RoomType.DINING);
        Room kitchen = new Room(650, 425, 295, 110, Room.RoomType.KITCHEN);
        Room garage = new Room(650, 538, 295, 107, Room.RoomType.GARAGE);

        bp.addRoom(bed1); bp.addRoom(bed2); bp.addRoom(bed3); bp.addRoom(bed4);
        bp.addRoom(living); bp.addRoom(dining); bp.addRoom(kitchen); bp.addRoom(garage);

        // Doors
        bp.addDoor(new Door(140, 418));
        bp.addDoor(new Door(350, 418));
        bp.addDoor(new Door(560, 418));
        bp.addDoor(new Door(790, 418));
        bp.addDoor(new Door(385, 530));
        bp.addDoor(new Door(650, 490));

        // Windows
        for (int x = 90; x < 900; x += 200) bp.addWindow(new Window(x, 50));
        bp.addWindow(new Window(50, 520));
        bp.addWindow(new Window(950, 520));

        // Sensors
        bp.addSensor(new Sensor(80, 80, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(310, 80, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(540, 80, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(760, 80, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(80, 470, Sensor.SensorType.TEMPERATURE));
        bp.addSensor(new Sensor(680, 450, Sensor.SensorType.SMOKE));
        bp.addSensor(new Sensor(900, 80, Sensor.SensorType.SECURITY));
        bp.addSensor(new Sensor(420, 470, Sensor.SensorType.HUMIDITY));

        return bp;
    }

    /**
     * Villa Blueprint — large luxury home
     */
    public static Blueprint createVilla() {
        Blueprint bp = new Blueprint("Villa", Blueprint.BlueprintType.VILLA, 1100, 750);

        // Outer walls
        bp.addWall(new Wall(50, 50, 1050, 50));
        bp.addWall(new Wall(1050, 50, 1050, 700));
        bp.addWall(new Wall(1050, 700, 50, 700));
        bp.addWall(new Wall(50, 700, 50, 50));

        // Interior
        bp.addWall(new Wall(350, 50, 350, 480));
        bp.addWall(new Wall(700, 50, 700, 480));
        bp.addWall(new Wall(50, 480, 1050, 480));
        bp.addWall(new Wall(550, 480, 550, 700));
        bp.addWall(new Wall(550, 265, 700, 265));

        // Rooms
        Room masterBed = new Room(55, 55, 290, 420, Room.RoomType.BEDROOM);
        masterBed.setLabel("Master Bedroom");

        Room bed2 = new Room(355, 55, 340, 205, Room.RoomType.BEDROOM);
        bed2.setLabel("Bedroom 2");

        Room office = new Room(355, 265, 340, 210, Room.RoomType.OFFICE);

        Room bed3 = new Room(705, 55, 340, 420, Room.RoomType.BEDROOM);
        bed3.setLabel("Bedroom 3");

        Room living = new Room(55, 485, 490, 210, Room.RoomType.LIVING_ROOM);
        Room kitchen = new Room(555, 485, 490, 100, Room.RoomType.KITCHEN);
        Room dining = new Room(555, 588, 490, 107, Room.RoomType.DINING);

        bp.addRoom(masterBed); bp.addRoom(bed2); bp.addRoom(office);
        bp.addRoom(bed3); bp.addRoom(living); bp.addRoom(kitchen); bp.addRoom(dining);

        // Doors
        bp.addDoor(new Door(180, 478));
        bp.addDoor(new Door(480, 478));
        bp.addDoor(new Door(820, 478));
        bp.addDoor(new Door(355, 178));
        bp.addDoor(new Door(555, 530));

        // Windows
        bp.addWindow(new Window(100, 50));
        bp.addWindow(new Window(450, 50));
        bp.addWindow(new Window(800, 50));
        bp.addWindow(new Window(50, 600));
        bp.addWindow(new Window(1050, 600));
        bp.addWindow(new Window(1050, 200));

        // Sensors
        bp.addSensor(new Sensor(90, 90, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(400, 90, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(750, 90, Sensor.SensorType.MOTION));
        bp.addSensor(new Sensor(90, 550, Sensor.SensorType.TEMPERATURE));
        bp.addSensor(new Sensor(600, 510, Sensor.SensorType.SMOKE));
        bp.addSensor(new Sensor(1000, 90, Sensor.SensorType.SECURITY));
        bp.addSensor(new Sensor(400, 310, Sensor.SensorType.HUMIDITY));
        bp.addSensor(new Sensor(750, 550, Sensor.SensorType.LIGHT));

        return bp;
    }
}
