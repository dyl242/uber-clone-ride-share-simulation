package uber;

import java.util.HashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The core Dispatch class that instantiates and manages everything for Nuber
 *
 *
 *
 */
public class NuberDispatch {

    /**
     * The maximum number of idle drivers that can be awaiting a booking
     */
    private final int MAX_DRIVERS = 999;

    private boolean logEvents = false;

    private ArrayBlockingQueue<Driver> idleDrivers;

    private HashMap<String, NuberRegion> regions;

    AtomicInteger bookingsAwaitingDriver;

    /**
     * Creates a new dispatch object and instantiates all provided regions.
     *
     * @param regionInfo Map of region names and the max simultaneous bookings
     * they can handle
     * @param logEvents Whether logEvent should print out events passed to it
     */
    public NuberDispatch(HashMap<String, Integer> regionInfo, boolean logEvents) {
        this.logEvents = logEvents;
        System.out.println("Creating Nuber Dispatch");

        // create driver queue with a max of 'MAX_DRIVERS'
        this.idleDrivers = new ArrayBlockingQueue<>(MAX_DRIVERS);

        // create a region hashmap to store regions
        this.regions = new HashMap<>();

        System.out.println("Creating " + regionInfo.size() + " regions");

        // create new regions for the required regions
        for (String regionName : regionInfo.keySet()) {
            int maxJobs = regionInfo.get(regionName);
            NuberRegion region = new NuberRegion(this, regionName, maxJobs);
            regions.put(regionName, region);
        }

        System.out.println("Done creating " + regionInfo.size() + " regions");

        // list of bookings for drivers
        this.bookingsAwaitingDriver = new AtomicInteger(0);
    }

    /**
     * Adds a driver to the queue of idle drivers.
     *
     * @param The driver to add to the queue.
     * @return Returns true if driver was added to the queue
     */
    public boolean addDriver(Driver newDriver) {
        try {
            // offer an iddle driver (thread safe)
            return idleDrivers.offer(newDriver);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Gets a driver from the front of the queue
     *
     * @return A driver that has been removed from the queue
     */
    public Driver getDriver() {
        try {
            return idleDrivers.take();
        } catch (InterruptedException e) {
            return null;
        }
    }

    /**
     * Prints out the string booking + ": " + message to the standard output
     * only if the logEvents variable passed into the constructor was true
     *
     * @param booking The booking that's responsible for the event occurring
     * @param message The message to show
     */
    public void logEvent(Booking booking, String message) {

        if (!logEvents) {
            return;
        }

        System.out.println(booking + ": " + message);

    }

    /**
     * Books a given passenger into a given Nuber region.
     *
     * Returns null if the region does not exist or has been shut down.
     *
     * @param passenger The passenger to book
     * @param region The region to book them into
     * @return returns a Future<BookingResult> object
     */
    public Future<BookingResult> bookPassenger(Passenger passenger, String region) {
        // get nuberRegion for region name
        NuberRegion nuberRegion = regions.get(region);

        if (nuberRegion == null) {
            return null;
        }

        // book passenger if numberRegion exists
        return nuberRegion.bookPassenger(passenger);
    }

    /**
     * Gets the number of non-completed bookings that are awaiting a driver from
     * dispatch
     *
     * @return Number of bookings awaiting driver, across ALL regions
     */
    public int getBookingsAwaitingDriver() {
        return bookingsAwaitingDriver.get();
    }

    /**
     * Tells all regions to finish existing bookings already allocated, and stop
     * accepting new bookings
     */
    public void shutdown() {
        // handles ending safely
        for (NuberRegion region : regions.values()) {
            region.shutdown();
        }
    }

}
