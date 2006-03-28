/**
 * Copyright © 2006 Jonathan M. Cheyer
 * All rights reserved.
 * 
 * Licensed under GPL Version 2.
 * http://www.gnu.org/licenses/gpl.html
 */
package org.nlsaugment.driver;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.nlsaugment.driver.javakeyset.JavaKeysetDriver;

public final class KeysetDriverFactory {
  
  public static final String KEYSET_DRIVER_CLASS_NAME = "org.nlsaugment.keyset.classname";
  /**
   * Return the default KeysetDriver implementation.
   * @return
   */
  public static KeysetDriver getDriver() throws KeysetNotFoundException {
    return JavaKeysetDriver.getInstance();
  }
  
  /**
   * Return a specific KeysetDriver implementation. 
   * @param driverClassName the name of the keyset driver class.
   * @return
   */
  public static KeysetDriver getDriver(final String driverClassName) throws KeysetNotFoundException {
    try {
      final Class clazz = Class.forName(driverClassName);
      final Method method = clazz.getMethod("getInstance", new Class[] {});
      Object driver = method.invoke(clazz, new Object[] {});
      return (KeysetDriver) driver;
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    } catch (NoSuchMethodException e) {
      throw new RuntimeException(e);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    } catch (InvocationTargetException e) {
      throw new RuntimeException(e);
    }
  }
}
