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
package com.eteks.sweethome3d.j3d;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.URL;

import com.microcrowd.loader.java3d.max3ds.Loader3DS;
import com.sun.j3d.loaders.IncorrectFormatException;
import com.sun.j3d.loaders.Loader;
import com.sun.j3d.loaders.ParsingErrorException;
import com.sun.j3d.loaders.Scene;
import com.sun.j3d.loaders.lw3d.Lw3dLoader;

/** Built-in model formats, in file chooser order, with their loader priority. */
public enum ModelFormat {
  OBJ(".obj", "OBJ - Wavefront", 0),
  LWS(".lws", "LWS - LightWave Scene", 3),
  THREE_DS(".3ds", "3DS - 3D Studio", 2),
  DAE(".dae", "DAE - Collada", 1);

  private final String extension;
  private final String description;
  private final int loaderIndex;

  ModelFormat(String extension, String description, int loaderIndex) {
    this.extension = extension;
    this.description = description;
    this.loaderIndex = loaderIndex;
  }

  public String getExtension() {
    return this.extension;
  }

  public String getDescription() {
    return this.description;
  }

  static class LoaderFactory {
    static Loader[] createDefaultLoaders() {
      ModelFormat[] formats = values();
      Loader[] loaders = new Loader[formats.length];
      for (ModelFormat format : formats) {
        loaders[format.loaderIndex] = createLoader(format);
      }
      return loaders;
    }

    private static Loader createLoader(ModelFormat format) {
      switch (format) {
        case OBJ: return new OBJLoader();
        case LWS: return new Lw3dLoader();
        case THREE_DS: return create3DSLoader();
        case DAE: return new DAELoader();
        default: throw new AssertionError(format);
      }
    }

    private static Loader3DS create3DSLoader() {
      return new Loader3DS() {
      @Override
      public Scene load(URL url) throws FileNotFoundException, IncorrectFormatException {
        try {
          // Check magic number 0x4D4D
          InputStream in = url.openStream();
          int b1 = in.read();
          int b2 = in.read();
          if (b1 != 0x4D || b2 != 0x4D) {
            throw new IncorrectFormatException("Bad magic number");
          }
          in.close();
        } catch (FileNotFoundException ex) {
          throw ex;
        } catch (IOException ex) {
          throw new ParsingErrorException("Can't read url " + url);
        }

        PrintStream defaultSystemErrorStream = System.err;
        try {
          // Ignore stack traces on System.err during 3DS file loading
          System.setErr(new PrintStream (new OutputStream() {
              @Override
              public void write(int b) throws IOException {
                // Do nothing
              }
            }));
          // Default load
          return super.load(url);
        } finally {
          // Reset default err print stream
          System.setErr(defaultSystemErrorStream);
        }
      }
    };
    }
  }
}
