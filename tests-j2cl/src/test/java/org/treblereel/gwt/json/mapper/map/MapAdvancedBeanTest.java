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

package org.treblereel.gwt.json.mapper.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.j2cl.junit.apt.J2clTestInput;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Test;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.BeanWithTypeSerializer;
import org.treblereel.gwt.json.mapper.subtype.Animal;
import org.treblereel.gwt.json.mapper.subtype.Cat;
import org.treblereel.gwt.json.mapper.subtype.Dog;

@J2clTestInput(MapAdvancedBeanTest.class)
public class MapAdvancedBeanTest {

  private final MapAdvancedBean_JsonMapperImpl mapper = MapAdvancedBean_JsonMapperImpl.INSTANCE;
  private final MapCreatorBean_JsonMapperImpl creatorMapper =
      MapCreatorBean_JsonMapperImpl.INSTANCE;

  @Test
  public void testPolymorphicValues() {
    Cat cat = new Cat();
    cat.setIsCat(true);
    Dog dog = new Dog();
    dog.setIsDog(true);
    Map<String, Animal> animals = new LinkedHashMap<>();
    animals.put("tom", cat);
    animals.put("rex", dog);
    MapAdvancedBean bean = new MapAdvancedBean();
    bean.setAnimals(animals);

    String json = mapper.toJSON(bean);
    assertEquals(
        "{\"animals\":{\"tom\":{\"@type\":\"cat\",\"isCat\":true},"
            + "\"rex\":{\"@type\":\"dog\",\"isDog\":true}}}",
        json);

    MapAdvancedBean result = mapper.fromJSON(json);
    assertTrue(result.getAnimals().get("tom") instanceof Cat);
    assertTrue(result.getAnimals().get("rex") instanceof Dog);
    assertEquals(json, mapper.toJSON(result));
  }

  @Test
  public void testCustomSerializedValues() {
    Map<String, BeanWithTypeSerializer> custom = new LinkedHashMap<>();
    custom.put("a", new BeanWithTypeSerializer("first"));
    MapAdvancedBean bean = new MapAdvancedBean();
    bean.setCustom(custom);

    String json = mapper.toJSON(bean);
    assertEquals("{\"custom\":{\"a\":{\"__value2__\":\"first\"}}}", json);
    assertEquals("first", mapper.fromJSON(json).getCustom().get("a").getValue());
  }

  @Test
  public void testCreatorParameter() {
    Map<MapColor, Integer> scores = new LinkedHashMap<>();
    scores.put(MapColor.GREEN, 3);
    scores.put(MapColor.RED, 1);

    String json = creatorMapper.toJSON(new MapCreatorBean(scores));
    assertEquals("{\"scores\":{\"GREEN\":3,\"RED\":1}}", json);
    assertEquals(scores, creatorMapper.fromJSON(json).getScores());
  }
}
