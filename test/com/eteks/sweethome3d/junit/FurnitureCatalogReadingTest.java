package com.eteks.sweethome3d.junit;

import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.net.URL;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.PropertyResourceBundle;

import junit.framework.TestCase;

import com.eteks.sweethome3d.io.DefaultFurnitureCatalog;
import com.eteks.sweethome3d.model.CatalogDoorOrWindow;
import com.eteks.sweethome3d.model.CatalogLight;
import com.eteks.sweethome3d.model.CatalogPieceOfFurniture;

public class FurnitureCatalogReadingTest extends TestCase {
  private static final String REQUIRED_FIELDS =
      "name#1=Desk\nwidth#1=90\ndepth#1=45\nheight#1=75\nmovable#1=true\n"
      + "icon#1=file:/catalog-icon.png\nmodel#1=file:/catalog-model.obj\n";
  private static final String FURNITURE = "doorOrWindow#1=false\n";

  private TestCatalog catalog;

  @Override
  protected void setUp() {
    this.catalog = new TestCatalog();
  }

  public void testReadsOrdinaryFurnitureWithPriceAndTax() throws IOException {
    CatalogPieceOfFurniture piece = readPiece(FURNITURE
        + "grade#1=4.5\nprice#1=9.90\nvalueAddedTaxPercentage#1=0.20\n");

    assertEquals(CatalogPieceOfFurniture.class, piece.getClass());
    assertEquals("Desk", piece.getName());
    assertEquals(90f, piece.getWidth(), 0f);
    assertEquals(Float.valueOf(4.5f), piece.getGrade());
    assertEquals(new BigDecimal("9.90"), piece.getPrice());
    assertEquals(new BigDecimal("0.20"), piece.getValueAddedTaxPercentage());
  }

  public void testCreatesDoorOrWindowWhenFlagIsSet() throws IOException {
    CatalogPieceOfFurniture piece = readPiece("doorOrWindow#1=true\n");

    assertTrue(piece instanceof CatalogDoorOrWindow);
  }

  public void testCreatesLightWhenLightSourceIsPresent() throws IOException {
    CatalogPieceOfFurniture piece = readPiece(FURNITURE
        + "lightSourceX#1=1\nlightSourceY#1=2\nlightSourceZ#1=3\nlightSourceColor#1=255\n");

    assertTrue(piece instanceof CatalogLight);
    assertEquals(1, ((CatalogLight)piece).getLightSources().length);
  }

  public void testReturnsNullWhenNameIsMissing() throws IOException {
    String fieldsWithoutName = REQUIRED_FIELDS.substring(REQUIRED_FIELDS.indexOf('\n') + 1);

    assertNull(this.catalog.read(fieldsWithoutName + FURNITURE));
  }

  public void testUsesEmptyOrNullValuesForMissingOptionalFields() throws IOException {
    CatalogPieceOfFurniture piece = readPiece(FURNITURE);

    assertNotNull(piece);
    assertEquals(0, piece.getTags().length);
    assertNull(piece.getCreationDate());
    assertNull(piece.getGrade());
    assertNull(piece.getPrice());
    assertNull(piece.getValueAddedTaxPercentage());
  }

  public void testReadsCreationDateAndSplitsTags() throws IOException {
    CatalogPieceOfFurniture piece = readPiece(FURNITURE
        + "creationDate#1=2013-04-15\ntags#1=wood, modern\n");
    Calendar date = Calendar.getInstance();
    date.clear();
    date.set(2013, Calendar.APRIL, 15);

    assertEquals(Long.valueOf(date.getTimeInMillis()), piece.getCreationDate());
    assertEquals(Arrays.asList("wood", "modern"), Arrays.asList(piece.getTags()));
  }

  public void testRejectsInvalidCreationDate() throws IOException {
    try {
      readPiece(FURNITURE + "creationDate#1=invalid\n");
      fail("Invalid creation date must be rejected");
    } catch (IllegalArgumentException ex) {
      assertTrue(ex.getCause() instanceof ParseException);
    }
  }

  public void testRejectsInvalidPrice() throws IOException {
    try {
      readPiece(FURNITURE + "price#1=invalid\n");
      fail("Invalid price must be rejected");
    } catch (NumberFormatException expected) {
      // The catalog rejects a price that isn't a number.
    }
  }

  private CatalogPieceOfFurniture readPiece(String extraFields) throws IOException {
    return this.catalog.read(REQUIRED_FIELDS + extraFields);
  }

  private static class TestCatalog extends DefaultFurnitureCatalog {
    TestCatalog() {
      super(new URL[0]);
    }

    CatalogPieceOfFurniture read(String fields) throws IOException {
      return readPieceOfFurniture(new PropertyResourceBundle(new StringReader(fields)), 1, null, null);
    }
  }
}
