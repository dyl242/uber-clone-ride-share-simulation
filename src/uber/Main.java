package uber;

import java.util.HashMap;

public class Main {

    public static void main(String[] args) throws Exception {

        // enable/disable console event logging
        boolean logEvents = true;

        HashMap<String, Integer> testRegions = new HashMap<>();
        testRegions.put("Test Region", 50);


        Passenger testPassenger = new Passenger("Alex", 100);

        Driver testDriver = new Driver("Barbara", 100);
        try {
            testDriver.pickUpPassenger(testPassenger);

            testDriver.driveToDestination();
        } catch (Exception e) {
            e.printStackTrace();
        }

        //test creating a dispatch object
        NuberDispatch dispatch = new NuberDispatch(testRegions, logEvents);

        //test creating a new region
        NuberRegion region = new NuberRegion(dispatch, "Test Region", 10);

        //test adding a driver to dispatch
        dispatch.addDriver(testDriver);

        //test booking a single passenger
        dispatch.bookPassenger(testPassenger, "Test Region");

        //shutdown the dispatch when it's done
        dispatch.shutdown();

        HashMap<String, Integer> regions = new HashMap<>();
        regions.put("North", 50);
        regions.put("South", 50);

        new Simulation(regions, 1, 10, 1000, logEvents);
        new Simulation(regions, 5, 10, 1000, logEvents);
        new Simulation(regions, 10, 10, 1000, logEvents);
        new Simulation(regions, 10, 100, 1000, logEvents);
        new Simulation(regions, 1, 50, 1000, logEvents);
    }

}
