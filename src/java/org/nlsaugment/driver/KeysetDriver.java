/**
 * Copyright © 2006 Jonathan M. Cheyer
 * All rights reserved.
 *
 * Licensed under GPL Version 2.
 * http://www.gnu.org/licenses/gpl.html
 */
package org.nlsaugment.driver;

import org.nlsaugment.event.KeysetListener;

public interface KeysetDriver {
  
  /**
   * Return the name of the keyset driver implementation.
   * @return the name of the driver.
   */
  public String getName();
  
  /**
   * Register a new KeysetListener with the driver. When events occur, the listener
   * will receive them.
   * @param listener the KeysetListener to register
   * @throws KeysetNotFoundException if no keyset is plugged into, or recognized by, the computer.
   * @see KeysetListener
   */
  public void register(final KeysetListener listener);
  
  /**
   * Perform any initialization that the driver needs to do, and then start the driver.
   * The KeysetDriver implementation is expected to successfully be instantiated without throwing
   * any exceptions. The check for whether a keyset is plugged in should occur during the start()
   * method.
   * @throws KeysetNotFoundException if a chord keyset it not located on the system
   */
  public void start() throws KeysetNotFoundException;
 
  /**
   * Stop the driver, and then perform any cleanup that the driver needs to do.
   */
  public void stop();
  
  /**
   * Returns true if the driver is currently running, false otherwise.
   * @return true if the driver was started
   */
  public boolean isRunning();
}
