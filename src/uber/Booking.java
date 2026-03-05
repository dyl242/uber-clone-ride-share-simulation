package uber;

import java.util.Date;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Booking represents the overall "job" for a passenger getting to their
 * destination.
 *
 * It begins with a passenger, and when the booking is commenced by the region
 * responsible for it, an available driver is allocated from dispatch. If no
 * driver is available, the booking waits until one is. When the passenger
 * arrives at the destination, a BookingResult object is returned with the
 * overall information for the booking.
 *
 * Trip duration is tracked from creation to drop-off using Date.getTime().
 * Booking IDs are globally unique and sequentially allocated in a thread-safe
 * manner using an AtomicInteger.
 */
public class Booking implements Callable<BookingResult> {

    // thread safe counter
    private static AtomicInteger nextBookingID = new AtomicInteger(1);

    //variables
    private int bookingID;
    private NuberDispatch dispatch;
    private Passenger passenger;
    private Driver driver;
    private long startTime;

    /**
     * Creates a new booking for a given Nuber dispatch and passenger, noting
     * that no driver is provided as it will depend on whether one is available
     * when the region can begin processing this booking.
     *
     * @param dispatch
     * @param passenger
     */
    public Booking(NuberDispatch dispatch, Passenger passenger) {

        this.dispatch = dispatch;
        // match example output
        dispatch.logEvent(this, "Creating booking");
        this.passenger = passenger;

        // create booking id
        this.bookingID = nextBookingID.getAndIncrement();

        // store current time
        this.startTime = new Date().getTime();

        // no driver initially
        this.driver = null;

    }

    /**
     * Executes the booking on whichever thread the region's executor assigns.
     * Blocks waiting for a driver to become available, then simulates pick-up
     * and drop-off before returning the driver to the idle pool.
     *
     * @return A BookingResult containing the booking ID, passenger, driver,
     *         and total trip duration in milliseconds
     */
    public BookingResult call() {
        try {

            dispatch.logEvent(this, "Starting booking, getting driver");

            // counter
            dispatch.bookingsAwaitingDriver.incrementAndGet();
            // get driver from dispatch
            this.driver = dispatch.getDriver();
            // decrease counter
            dispatch.bookingsAwaitingDriver.decrementAndGet();

            dispatch.logEvent(this, "Starting, on way to passenger");

            // pickup passenger
            driver.pickUpPassenger(passenger);

            dispatch.logEvent(this, "Collected passenger, on way to destination");

            driver.driveToDestination();

            // store end time
            long endTime = new Date().getTime();

            // calculate trip time
            long tripDuration = endTime - startTime;

            dispatch.logEvent(this, "At destination, driver is now free");

            // return driver to dispatch
            dispatch.addDriver(driver);

            // return booking result
            return new BookingResult(bookingID, passenger, driver, tripDuration);

            // error handling
        } catch (InterruptedException e) {
            return null;
        }
    }

    /**
     * @return "bookingID:driverName:passengerName", using "null" for any
     *         unassigned driver or passenger
     */
    @Override
    public String toString() {
        String driverName = (driver != null) ? driver.name : "null";
        String passengerName = (passenger != null) ? passenger.name : "null";

        return bookingID + ":" + driverName + ":" + passengerName;
    }

}
