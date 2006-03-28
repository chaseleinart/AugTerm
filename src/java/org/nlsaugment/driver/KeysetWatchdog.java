/**
 * Copyright © 2006 Jonathan M. Cheyer
 * All rights reserved.
 * 
 * Licensed under GPL Version 2.
 * http://www.gnu.org/licenses/gpl.html
 */
package org.nlsaugment.driver;

import java.util.logging.Logger;

public final class KeysetWatchdog {
  private static final int __sleepTime = 500; // milliseconds
  private static final Logger __logger = Logger.getLogger(KeysetWatchdog.class.getName());
  private static KeysetWatchdog __watchdog;
  private final KeysetDriver _driver;
  private boolean _isRunning;

  /**
   * The KeysetWatchdog only runs when the keyset driver is not running. Its task is to keep
   * trying to poll the keyset (default every 500 milliseconds) to see if it is available. It
   * does this just by trying to run KeysetDriver.start() and see if it succeeds. Once the keyset
   * is started and the driver is listening, the watchdog shuts itself down. If at some point in
   * time, the driver finds itself unable to read from the keyset (keyset is unplugged, or a problem
   * with the low-level driver), then the driver is responsible to call KeysetDriver.stop() and
   * start the KeysetWatchdog thread.
   * @param driver
   */
  private KeysetWatchdog(final KeysetDriver driver) {
    _driver = driver;
  }
  
  public synchronized static KeysetWatchdog getInstance(final KeysetDriver driver) {
    if (__watchdog == null) {
      if (driver == null) {
        throw new RuntimeException("driver is null");
      }
      __watchdog = new KeysetWatchdog(driver);
    } else {
      if (! __watchdog._driver.equals(driver)) {
        throw new RuntimeException("driver parameter is different, what gives?");
      }
    }
    return __watchdog;
  }
  
  public synchronized void start() {
    __logger.fine("Trying to start KeysetWatchDog");
    if (this._isRunning) {
      return;  // another thread already called me to start
    }
    __logger.fine("Started KeysetWatchDog");
    this._isRunning = true;
    new WatchdogThread().start();
  }
  
  private static final class WatchdogThread extends Thread {    
    public WatchdogThread() {}
    
    public void run() {
      __logger.fine("Started WatchdogThread");
      while (true) {
        try {
          __watchdog._driver.start();
          __watchdog._isRunning = false;
          __logger.fine("Stopping WatchdogThread");
          break; // driver start succeeded, so watchdog can stop
        } catch (KeysetNotFoundException e) {
          try {          
            super.sleep(KeysetWatchdog.__sleepTime);
          } catch (InterruptedException ie) {
            __logger.severe("unexpected situation - InterruptedException"); // this should never occur
            throw new RuntimeException(ie); 
          }
        }
      }
    } 
  }
}
