package com.eteks.sweethome3d.junit;

import junit.framework.TestCase;

import com.eteks.sweethome3d.model.Level;
import com.eteks.sweethome3d.model.Wall;

public class WallVisibilityTest extends TestCase {
  private Wall wall;
  private Level groundLevel;

  @Override
  protected void setUp() {
    this.wall = new Wall(0, 0, 100, 0, 10, 250);
    this.groundLevel = levelAt(0);
    this.wall.setLevel(this.groundLevel);
  }

  public void testVisibleOnOwnLevel() {
    assertTrue(this.wall.isAtLevel(this.groundLevel));
  }

  public void testNotVisibleWhenWallLevelIsMissing() {
    this.wall.setLevel(null);
    assertFalse(this.wall.isAtLevel(this.groundLevel));
  }

  public void testNotVisibleWhenSelectedLevelIsMissing() {
    assertFalse(this.wall.isAtLevel(null));
  }

  public void testNotVisibleBelowBase() {
    assertFalse(this.wall.isAtLevel(levelAt(-1)));
  }

  public void testVisibleOnDifferentLevelAtBaseElevation() {
    assertTrue(this.wall.isAtLevel(levelAt(0)));
  }

  public void testVisibleJustBelowTop() {
    assertTrue(this.wall.isAtLevel(levelAt(249)));
  }

  public void testNotVisibleAtExactTopElevation() {
    assertFalse(this.wall.isAtLevel(levelAt(250)));
  }

  public void testNotVisibleAboveTop() {
    assertFalse(this.wall.isAtLevel(levelAt(251)));
  }

  private static Level levelAt(float elevation) {
    return new Level("Test level", elevation, 20, 250);
  }
}
