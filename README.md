# Ride-Share Dispatch Simulation

A multi-threaded ride-share dispatch system written in Java, modelled on the core mechanics of an Uber-style platform.

## Overview

The simulation models a dispatch centre managing drivers and passengers across multiple geographic regions. Each region processes bookings concurrently using a thread pool, while a shared driver queue coordinates access across regions using Java's blocking concurrency primitives.

## Architecture

| Class | Responsibility |
|---|---|
| `NuberDispatch` | Central coordinator — manages the idle driver pool and routes bookings to regions |
| `NuberRegion` | Owns a fixed-size `ExecutorService` that caps simultaneous active bookings per region |
| `Booking` | A `Callable<BookingResult>` — acquires a driver, simulates pick-up and drop-off, then releases the driver |
| `Driver` / `Passenger` | Simulate travel time via thread sleep |
| `BookingResult` | Immutable result object capturing booking ID, passenger, driver, and trip duration |
| `Simulation` | Spins up configurable numbers of drivers and passengers and runs them through dispatch |

## Concurrency Design

- Drivers are held in an `ArrayBlockingQueue` — `getDriver()` blocks until one is available, naturally queuing bookings that arrive faster than drivers can serve them
- Booking IDs are allocated with an `AtomicInteger` to ensure uniqueness across concurrent threads
- Each region uses a bounded `ExecutorService` to limit simultaneous rides, preventing unbounded resource consumption
- Bookings awaiting a driver are tracked with an `AtomicInteger` counter accessible via `getBookingsAwaitingDriver()`

## Running

Compile and run `AssignmentDriver` (the entry point) from the `src/` directory:

```bash
javac -d bin src/uber/*.java
java -cp bin uber.AssignmentDriver
```

The `Simulation` class accepts configurable parameters for number of drivers, passengers, max sleep time (simulated trip duration), and regions.
