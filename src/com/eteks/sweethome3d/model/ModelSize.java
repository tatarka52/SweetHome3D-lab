/*
 * ModelMaterialsController.java 26 oct. 2012
 *
 * Sweet Home 3D, Copyright (c) 2012 Emmanuel PUYBARET / eTeks <info@eteks.com>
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
package com.eteks.sweethome3d.model;

/**
 * The width, depth and height of a 3D model.
 */
public final class ModelSize {
  private final float width;
  private final float depth;
  private final float height;

  public ModelSize(float width, float depth, float height) {
    this.width = width;
    this.depth = depth;
    this.height = height;
  }

  public float getWidth() {
    return this.width;
  }

  public float getDepth() {
    return this.depth;
  }

  public float getHeight() {
    return this.height;
  }
}
