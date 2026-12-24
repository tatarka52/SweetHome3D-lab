/*
 * FileUserPreferences.java 18 sept 2006
 *
 * Sweet Home 3D, Copyright (c) 2006 Emmanuel PUYBARET / eTeks <info@eteks.com>
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */
package com.eteks.sweethome3d.io;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.prefs.Preferences;

/** Reads and writes the numbered keys of the recent homes list. */
public final class RecentHomesStorage {
  private static final String KEY_PREFIX = "recentHomes#";

  private RecentHomesStorage() {
  }

  private interface Storage {
    String get(String key);
    void put(String key, String value);
    void remove(String key);
  }

  private static Storage storage(final Preferences preferences) {
    return new Storage() {
      public String get(String key) { return preferences.get(key, null); }
      public void put(String key, String value) { preferences.put(key, value); }
      public void remove(String key) { preferences.remove(key); }
    };
  }

  private static Storage storage(final Properties properties) {
    return new Storage() {
      public String get(String key) { return properties.getProperty(key); }
      public void put(String key, String value) { properties.setProperty(key, value); }
      public void remove(String key) { /* Preserve the applet's existing storage behavior. */ }
    };
  }

  public static List<String> read(Preferences preferences, int limit) {
    return read(storage(preferences), limit);
  }

  public static List<String> read(Properties properties, int limit) {
    return read(storage(properties), limit);
  }

  public static void write(Preferences preferences, List<String> homes, int limit) {
    write(storage(preferences), homes, limit);
  }

  public static void write(Properties properties, List<String> homes, int limit) {
    write(storage(properties), homes, limit);
  }

  private static List<String> read(Storage storage, int limit) {
    List<String> homes = new ArrayList<String>();
    for (int i = 1; i <= limit; i++) {
      String home = storage.get(KEY_PREFIX + i);
      if (home != null) {
        homes.add(home);
      }
    }
    return homes;
  }

  private static void write(Storage storage, List<String> homes, int limit) {
    int i = 1;
    for (String home : homes) {
      if (i > limit) {
        break;
      }
      storage.put(KEY_PREFIX + i++, home);
    }
    for (; i <= limit; i++) {
      storage.remove(KEY_PREFIX + i);
    }
  }
}
