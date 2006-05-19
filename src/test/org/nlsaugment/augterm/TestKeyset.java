/**
 * Copyright © 2006 Jonathan M. Cheyer
 * All rights reserved.
 *
 * Licensed under GPL Version 2.
 * http://www.gnu.org/licenses/gpl.html
 */
package org.nlsaugment.augterm;

import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.nlsaugment.driver.KeysetDriver;
import org.nlsaugment.driver.KeysetDriverFactory;
import org.nlsaugment.driver.KeysetNotFoundException;
import org.nlsaugment.driver.javakeyset.JavaKeysetDriver;
import org.nlsaugment.event.KeysetAdapter;
import org.nlsaugment.event.KeysetEvent;

public final class TestKeyset {
  private static final Logger __logger = Logger.getLogger(TestKeyset.class.getName());
  private static final String __modeProperty = "mode";
  private final int _mode;
  private KeysetDriver _kd;

  public TestKeyset(final int mode) {
    this._mode = mode;
  }
  
  public void start() {
    if (System.getProperty(KeysetDriverFactory.KEYSET_DRIVER_CLASS_NAME) == null) {
      this._kd = KeysetDriverFactory.getDriver();
    } else {
      this._kd = KeysetDriverFactory.getDriver(System.getProperty(KeysetDriverFactory.KEYSET_DRIVER_CLASS_NAME));
    }
    try {
      this._kd.register(new SampleKeysetListener(this));
      this._kd.start();
    } catch (KeysetNotFoundException e) {
      System.out.println("keyset is not found.");
      e.printStackTrace();
    }
  }

  public void stop() {
    this._kd.stop();
  }

  public static final void main(String[] args) throws Exception {
    setLoggerLevel();
    System.out.println("Use -Dmode={0,1,2} to specify the mode.");
    System.out.println("Valid modes are:\n0 - keyTyped only\n1 - keyPressed and keyReleased only\n2 - all events");    
    int mode = 0;
    if (System.getProperty(TestKeyset.__modeProperty) != null) {
      final String modeString = System.getProperty(TestKeyset.__modeProperty);
      if ("1".equals(modeString)) {
        mode = 1;        
      } else if ("2".equals(modeString)) {
        mode = 2;
      }      
    }

    TestKeyset test = new TestKeyset(mode);
    test.start();
    
    System.out.println("\nType the 'z' character on the chord keyset to quit.\n");
  }

  /**
   * Change the logger level by running AugTerm with the "-loggerLevel" option.
   * For example:<br>
   * <code>java -cp augterm.jar org.nlsaugment.augterm.AugTerm -loggerLevel FINE</code>
   *
   */
  private static void setLoggerLevel() {
    if (System.getProperty("loggerLevel") != null) {
      final String param = System.getProperty("loggerLevel");
      Logger.getLogger("org.nlsaugment").setLevel(Level.parse(param));      
      Handler[] handlers = Logger.getLogger("").getHandlers();
      for (Handler handler : handlers) {
        if (handler instanceof ConsoleHandler) {
          handler.setLevel(Level.parse(param));          
        }
      }
      __logger.info("logging level is set to " + param);
    }
  }

  final class SampleKeysetListener extends KeysetAdapter {
    private TestKeyset _test;
    public SampleKeysetListener(final TestKeyset test) {
      this._test = test;
    }
    
    public void keyPressed(KeysetEvent event) {
      if (TestKeyset.this._mode > 0) {
        System.out.println("key " + event.getKeyCode() + " was pressed");
      }
    }
    
    public void keyReleased(KeysetEvent event) {
      if (TestKeyset.this._mode > 0) {
        System.out.println("key " + event.getKeyCode() + " was released");
      }
    }
    
    public void keyTyped(KeysetEvent event) {
      if (TestKeyset.this._mode == 0) {
        System.out.print(event.getKeyChar());
      } else if (TestKeyset.this._mode == 2) {
        System.out.println("The '" + event.getKeyChar() + "' character was typed\n");
      }
      if (event.getKeyChar() == 'z') {
        System.out.println("\nDone");
        _test.stop();
      }
    }
  }
}
