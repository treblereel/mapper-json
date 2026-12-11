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
package org.treblereel.gwt.json.mapper.records;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.google.j2cl.junit.apt.J2clTestInput;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Test;

@J2clTestInput(RecordTest.class)
public class RecordTest {

  private static final String PERSON_JSON =
      "{\"active\":true,\"address\":{\"city\":\"Paris\",\"zip\":75000},\"age\":30,"
          + "\"first_name\":\"John\",\"tags\":[\"a\",\"b\"],\"verified\":false}";

  public static PersonRecord createPerson() {
    return new PersonRecord(
        "John", 30, true, false, Arrays.asList("a", "b"), new AddressRecord("Paris", 75000));
  }

  @Test
  public void testSerialize() {
    assertEquals(PERSON_JSON, PersonRecord_JsonMapperImpl.INSTANCE.toJSON(createPerson()));
  }

  @Test
  public void testDeserialize() {
    assertEquals(createPerson(), PersonRecord_JsonMapperImpl.INSTANCE.fromJSON(PERSON_JSON));
  }

  @Test
  public void testMissingComponents() {
    PersonRecord person =
        PersonRecord_JsonMapperImpl.INSTANCE.fromJSON("{\"first_name\":\"John\"}");
    assertEquals(new PersonRecord("John", 0, null, false, null, null), person);
  }

  @Test
  public void testExplicitNull() {
    PersonRecord person =
        PersonRecord_JsonMapperImpl.INSTANCE.fromJSON("{\"first_name\":null,\"tags\":null}");
    assertEquals(new PersonRecord(null, 0, null, false, null, null), person);
  }

  @Test
  public void testRecordsInArrayAndMap() {
    Map<String, AddressRecord> byName = new LinkedHashMap<>();
    byName.put("hq", new AddressRecord("Paris", 75000));
    TeamRecord team = new TeamRecord(new AddressRecord[] {new AddressRecord("Rome", 100)}, byName);
    String json =
        "{\"byName\":{\"hq\":{\"city\":\"Paris\",\"zip\":75000}},"
            + "\"offices\":[{\"city\":\"Rome\",\"zip\":100}]}";
    assertEquals(json, TeamRecord_JsonMapperImpl.INSTANCE.toJSON(team));
    TeamRecord result = TeamRecord_JsonMapperImpl.INSTANCE.fromJSON(json);
    assertEquals(byName, result.byName());
    assertEquals(Arrays.asList(team.offices()), Arrays.asList(result.offices()));
  }

  @Test
  public void testTransientComponent() {
    SecretRecord_JsonMapperImpl mapper = SecretRecord_JsonMapperImpl.INSTANCE;
    assertEquals("{\"name\":\"n\"}", mapper.toJSON(new SecretRecord("n", "s")));
    assertEquals(new SecretRecord("n", null), mapper.fromJSON("{\"name\":\"n\",\"secret\":\"s\"}"));
  }

  @Test
  public void testExplicitCreatorWins() {
    assertEquals(
        new RangeRecord(1, 3),
        RangeRecord_JsonMapperImpl.INSTANCE.fromJSON("{\"from\":1,\"to\":2}"));
  }

  @Test
  public void testCompactConstructorException() {
    try {
      RangeRecord_JsonMapperImpl.INSTANCE.fromJSON("{\"from\":5,\"to\":1}");
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("from > to", e.getMessage());
    }
  }

  @Test
  public void testPolymorphicRecords() {
    Drawing drawing = new Drawing(new Circle(1.5), Arrays.asList(new Circle(2.5)));
    String json =
        "{\"main\":{\"@type\":\"circle\",\"radius\":1.5},"
            + "\"shapes\":[{\"@type\":\"circle\",\"radius\":2.5}]}";
    assertEquals(json, Drawing_JsonMapperImpl.INSTANCE.toJSON(drawing));
    assertEquals(drawing, Drawing_JsonMapperImpl.INSTANCE.fromJSON(json));
  }
}
