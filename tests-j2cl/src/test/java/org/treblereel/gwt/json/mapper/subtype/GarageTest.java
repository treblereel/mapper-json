/*
 * Copyright © 2022 Treblereel
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.treblereel.gwt.json.mapper.subtype;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.j2cl.junit.apt.J2clTestInput;
import jakarta.json.bind.JsonbException;
import java.util.Arrays;
import org.junit.Test;

@J2clTestInput(GarageTest.class)
public class GarageTest {

  private static final String JSON =
      "{\"main\":{\"name\":\"base\"},"
          + "\"vehicles\":[{\"kind\":\"car\",\"name\":\"c\",\"doors\":4},{\"name\":\"v\"}]}";

  private final Garage_JsonMapperImpl mapper = Garage_JsonMapperImpl.INSTANCE;

  public static Garage createGarage() {
    Vehicle base = new Vehicle();
    base.setName("base");
    Car car = new Car();
    car.setName("c");
    car.setDoors(4);
    Vehicle vehicle = new Vehicle();
    vehicle.setName("v");

    Garage garage = new Garage();
    garage.setMain(base);
    garage.setVehicles(Arrays.asList(car, vehicle));
    return garage;
  }

  @Test
  public void testBaseTypeIsWrittenWithoutTypeKey() {
    assertEquals(JSON, mapper.toJSON(createGarage()));
  }

  @Test
  public void testMissingTypeKeyIsReadAsBaseType() {
    Garage result = mapper.fromJSON(JSON);
    assertEquals(createGarage(), result);
    assertEquals(Vehicle.class, result.getMain().getClass());
    assertEquals(Car.class, result.getVehicles().get(0).getClass());
  }

  @Test
  public void testUnknownAlias() {
    try {
      mapper.fromJSON("{\"main\":{\"kind\":\"plane\",\"name\":\"p\"}}");
      fail();
    } catch (JsonbException e) {
      assertTrue(e.getMessage().contains("plane"));
    }
  }

  @Test
  public void testUnlistedSubtype() {
    Garage garage = new Garage();
    garage.setMain(new Truck());
    try {
      mapper.toJSON(garage);
      fail();
    } catch (JsonbException e) {
      // the class name is not asserted: it may be obfuscated in the compiled script
    }
  }

  @Test
  public void testMissingTypeKeyOfAbstractBaseType() {
    try {
      Cradle_JsonMapperImpl.INSTANCE.fromJSON("{\"animal\":{\"isDog\":true}}");
      fail();
    } catch (JsonbException e) {
      assertTrue(e.getMessage().contains("@type"));
    }
  }
}
