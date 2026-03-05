package uber;

public class Driver extends Person {

    // store onboard passenger
    private Passenger onboardPassenger;

    public Driver(String driverName, int maxSleep) {
        super(driverName, maxSleep);
    }

    /**
     * Stores the provided passenger as the driver's current passenger and then
     * sleeps the thread for between 0-maxDelay milliseconds.
     *
     * @param newPassenger Passenger to collect
     * @throws InterruptedException
     */
    public void pickUpPassenger(Passenger newPassenger) throws InterruptedException {
        //pickup passenger
        this.onboardPassenger = newPassenger;

        //get a pickup time to simulate driving to passenger
        int timeToPickup = (int) (Math.random() * maxSleep);
        Thread.sleep(timeToPickup);

    }

    /**
     * Sleeps the thread for the amount of time returned by the current
     * passenger's getTravelTime() function
     *
     * @throws InterruptedException
     */
    public void driveToDestination() throws InterruptedException {
        //get travel time and simulate drive
        int travelTime = onboardPassenger.getTravelTime();
        Thread.sleep(travelTime);
    }

}
