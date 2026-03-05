package uber;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * A single Nuber region that operates independently of other regions, other
 * than getting drivers from bookings from the central dispatch.
 *
 * A region has a maxSimultaneousJobs setting that defines the maximum number of
 * bookings that can be active with a driver at any time. For passengers booked
 * that exceed that active count, the booking is accepted, but must wait until a
 * position is available, and a driver is available.
 *
 * Bookings are not required to complete in FIFO order.
 */
public class NuberRegion {

    private NuberDispatch dispatch;
    private String regionName;
    private int maxSimultaneousJobs;

    private ExecutorService executor;

    private boolean isShutdown;

    /**
     * Creates a new Nuber region
     *
     * @param dispatch The central dispatch to use for obtaining drivers, and
     * logging events
     * @param regionName The regions name, unique for the dispatch instance
     * @param maxSimultaneousJobs The maximum number of simultaneous bookings
     * the region is allowed to process
     */
    public NuberRegion(NuberDispatch dispatch, String regionName, int maxSimultaneousJobs) {
        this.dispatch = dispatch;
        this.regionName = regionName;
        this.maxSimultaneousJobs = maxSimultaneousJobs;

        // thread pool ExecutorService with maxSimultaneousJobs threads
        executor = Executors.newFixedThreadPool(maxSimultaneousJobs);

        System.out.println("Creating Nuber region for " + regionName);

        // set shutdown false;
        isShutdown = false;
    }

    /**
     * Creates a booking for given passenger, and adds the booking to the
     * collection of jobs to process.
     *
     * Returns null if the region has been shut down.
     *
     * @param waitingPassenger
     * @return a Future that will provide the final BookingResult object from
     * the completed booking
     */
    public Future<BookingResult> bookPassenger(Passenger waitingPassenger) {
        // check shutdown
        if (isShutdown) {
            System.out.println("Booking rejected: Region " + regionName + " has been shutdown");
            return null;
        }

        // create booking obj
        Booking booking = new Booking(dispatch, waitingPassenger);

        return executor.submit(booking);
    }

    /**
     * Called by dispatch to tell the region to complete its existing bookings
     * and stop accepting any new bookings
     */
    public void shutdown() {

        // this stops accepting tasks
        // let existing ones finish
        isShutdown = true;
        executor.shutdown();
    }

}
