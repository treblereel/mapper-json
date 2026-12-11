/*
 * Copyright © 2024 Treblereel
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

package org.treblereel.gwt.json.mapper.jsonb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbConfig;
import jakarta.json.bind.JsonbException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import org.eclipse.yasson.JsonBindingProvider;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorColor;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorInnerBean;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorMixedBean;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorMixedBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorSimpleBean;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorSimpleBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorStaticFactoryBean;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorStaticFactoryBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithBoxedBean;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithBoxedBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithEnumBean;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithEnumBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithNestedBean;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithNestedBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableBoxedBean;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableBoxedBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableInnerBean;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableNestedBean;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableNestedBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.annotations.propertyorder.JsonbPropertyOrderTest;
import org.treblereel.gwt.json.mapper.annotations.propertyorder.JsonbPropertyOrderTest_ValueHolder_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.array.ArrayBoxedBean;
import org.treblereel.gwt.json.mapper.array.ArrayBoxedBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.array.ArrayOfPrimitivesBean;
import org.treblereel.gwt.json.mapper.array.ArrayOfPrimitivesBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.array.PojoArray;
import org.treblereel.gwt.json.mapper.array.PojoArray_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.boxed.BoxedBean;
import org.treblereel.gwt.json.mapper.boxed.BoxedBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.chainedsetters.MyBean;
import org.treblereel.gwt.json.mapper.chainedsetters.MyBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.collections.User;
import org.treblereel.gwt.json.mapper.collections.list.Users;
import org.treblereel.gwt.json.mapper.collections.list.Users_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.collections.set.UsersHashSet;
import org.treblereel.gwt.json.mapper.collections.set.UsersHashSet_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.collections.set.UsersSet;
import org.treblereel.gwt.json.mapper.collections.set.UsersSet_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.enums.MyBeanWithEnum;
import org.treblereel.gwt.json.mapper.enums.MyBeanWithEnum_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.enums.Type;
import org.treblereel.gwt.json.mapper.map.MapBean;
import org.treblereel.gwt.json.mapper.map.MapBeanTest;
import org.treblereel.gwt.json.mapper.map.MapBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.nulls.DefaultsBean;
import org.treblereel.gwt.json.mapper.nulls.DefaultsBean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.pojos.BeanOne;
import org.treblereel.gwt.json.mapper.pojos.BeanOne_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.pojos.BeanThree;
import org.treblereel.gwt.json.mapper.pojos.BeanTwo;
import org.treblereel.gwt.json.mapper.primitives.Bean;
import org.treblereel.gwt.json.mapper.primitives.Bean_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.records.PersonRecord;
import org.treblereel.gwt.json.mapper.records.PersonRecord_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.records.RecordTest;
import org.treblereel.gwt.json.mapper.subtype.Cat;
import org.treblereel.gwt.json.mapper.subtype.Cradle;
import org.treblereel.gwt.json.mapper.subtype.Cradle_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.subtype.Dog;
import org.treblereel.gwt.json.mapper.subtype.Garage;
import org.treblereel.gwt.json.mapper.subtype.GarageTest;
import org.treblereel.gwt.json.mapper.subtype.Garage_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.subtype.PetShop;
import org.treblereel.gwt.json.mapper.subtype.PetShop_JsonMapperImpl;
import org.treblereel.gwt.json.mapper.transitive.BeanWithTransientFields;
import org.treblereel.gwt.json.mapper.transitive.BeanWithTransientFields_JsonMapperImpl;

public class JsonbCompatibilityTest {

  private static Jsonb jsonb;

  @BeforeClass
  public static void setUp() {
    JsonbConfig config = new JsonbConfig().withNullValues(false);
    jsonb = new JsonBindingProvider().create().withConfig(config).build();
  }

  @AfterClass
  public static void tearDown() throws Exception {
    if (jsonb != null) {
      jsonb.close();
    }
  }

  // ========== Simple POJO ==========

  @Test
  public void testSimplePojo_mapperToYasson() {
    BeanOne bean = createBeanOne();
    String mapperJson = BeanOne_JsonMapperImpl.INSTANCE.toJSON(bean);
    BeanOne fromYasson = jsonb.fromJson(mapperJson, BeanOne.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testSimplePojo_yassonToMapper() {
    BeanOne bean = createBeanOne();
    String yassonJson = jsonb.toJson(bean);
    BeanOne fromMapper = BeanOne_JsonMapperImpl.INSTANCE.fromJSON(yassonJson);
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testSimplePojo_jsonEquality() {
    BeanOne bean = createBeanOne();
    assertJsonEquals(BeanOne_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== Nested objects ==========

  @Test
  public void testNestedObjects_mapperToYasson() {
    BeanOne bean = createNestedBeanOne();
    BeanOne fromYasson =
        jsonb.fromJson(BeanOne_JsonMapperImpl.INSTANCE.toJSON(bean), BeanOne.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testNestedObjects_yassonToMapper() {
    BeanOne bean = createNestedBeanOne();
    BeanOne fromMapper = BeanOne_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testNestedObjects_jsonEquality() {
    BeanOne bean = createNestedBeanOne();
    assertJsonEquals(BeanOne_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== Primitives ==========

  @Test
  public void testPrimitives_mapperToYasson() {
    Bean bean = createPrimitivesBean();
    String mapperJson = Bean_JsonMapperImpl.INSTANCE.toJSON(bean);
    Bean fromYasson = jsonb.fromJson(mapperJson, Bean.class);
    assertEquals(bean.getName(), fromYasson.getName());
    assertEquals(bean.get_int(), fromYasson.get_int());
    assertEquals(bean.get_long(), fromYasson.get_long());
    assertEquals(bean.get_double(), fromYasson.get_double(), 0.001);
    assertEquals(bean.get_float(), fromYasson.get_float(), 0.001f);
    assertEquals(bean.is_boolean(), fromYasson.is_boolean());
    assertEquals(bean.get_short(), fromYasson.get_short());
    assertEquals(bean.get_string(), fromYasson.get_string());
    assertEquals(bean.get_char(), fromYasson.get_char());
  }

  @Test
  public void testChar_writtenAsString() {
    Bean bean = createPrimitivesBean();
    JsonObject mapperJson =
        Json.createReader(new StringReader(Bean_JsonMapperImpl.INSTANCE.toJSON(bean))).readObject();
    JsonObject yassonJson = Json.createReader(new StringReader(jsonb.toJson(bean))).readObject();
    assertEquals(yassonJson.get("_char"), mapperJson.get("_char"));
    assertEquals(String.valueOf(bean.get_char()), mapperJson.getString("_char"));
  }

  @Test
  public void testChar_numberIsStillRead() {
    // documents written before characters became strings
    Bean fromMapper = Bean_JsonMapperImpl.INSTANCE.fromJSON("{\"_char\":65}");
    assertEquals('A', fromMapper.get_char());
  }

  @Test
  public void testPrimitives_yassonToMapper() {
    Bean bean = createPrimitivesBean();
    String yassonJson = jsonb.toJson(bean);
    Bean fromMapper = Bean_JsonMapperImpl.INSTANCE.fromJSON(yassonJson);
    assertEquals(bean.get_char(), fromMapper.get_char());
    assertEquals(bean.getName(), fromMapper.getName());
    assertEquals(bean.get_int(), fromMapper.get_int());
    assertEquals(bean.get_long(), fromMapper.get_long());
    assertEquals(bean.get_double(), fromMapper.get_double(), 0.001);
    assertEquals(bean.get_float(), fromMapper.get_float(), 0.001f);
    assertEquals(bean.is_boolean(), fromMapper.is_boolean());
    assertEquals(bean.get_short(), fromMapper.get_short());
    assertEquals(bean.get_string(), fromMapper.get_string());
  }

  // ========== Boxed types ==========

  @Test
  public void testBoxedTypes_mapperToYasson() {
    BoxedBean bean = createBoxedBean();
    BoxedBean fromYasson =
        jsonb.fromJson(BoxedBean_JsonMapperImpl.INSTANCE.toJSON(bean), BoxedBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testBoxedTypes_yassonToMapper() {
    BoxedBean bean = createBoxedBean();
    BoxedBean fromMapper = BoxedBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testBoxedTypes_jsonEquality() {
    BoxedBean bean = createBoxedBean();
    assertJsonEquals(BoxedBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== Primitive arrays ==========

  @Test
  public void testPrimitiveArrays_mapperToYasson() {
    ArrayOfPrimitivesBean bean = createPrimitiveArrayBean();
    ArrayOfPrimitivesBean fromYasson =
        jsonb.fromJson(
            ArrayOfPrimitivesBean_JsonMapperImpl.INSTANCE.toJSON(bean),
            ArrayOfPrimitivesBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testPrimitiveArrays_yassonToMapper() {
    ArrayOfPrimitivesBean bean = createPrimitiveArrayBean();
    ArrayOfPrimitivesBean fromMapper =
        ArrayOfPrimitivesBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testPrimitiveArrays_crossRoundTrip() {
    ArrayOfPrimitivesBean bean = createPrimitiveArrayBean();
    ArrayOfPrimitivesBean roundTripped =
        ArrayOfPrimitivesBean_JsonMapperImpl.INSTANCE.fromJSON(
            jsonb.toJson(
                jsonb.fromJson(
                    ArrayOfPrimitivesBean_JsonMapperImpl.INSTANCE.toJSON(bean),
                    ArrayOfPrimitivesBean.class)));
    assertEquals(bean, roundTripped);
  }

  // ========== Boxed arrays ==========

  @Test
  public void testBoxedArrays_mapperToYasson() {
    ArrayBoxedBean bean = createBoxedArrayBean();
    ArrayBoxedBean fromYasson =
        jsonb.fromJson(ArrayBoxedBean_JsonMapperImpl.INSTANCE.toJSON(bean), ArrayBoxedBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testBoxedArrays_yassonToMapper() {
    ArrayBoxedBean bean = createBoxedArrayBean();
    ArrayBoxedBean fromMapper = ArrayBoxedBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testBoxedArrays_jsonEquality() {
    ArrayBoxedBean bean = createBoxedArrayBean();
    assertJsonEquals(ArrayBoxedBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== POJO arrays ==========

  @Test
  public void testPojoArrays_mapperToYasson() {
    PojoArray bean = createPojoArray();
    PojoArray fromYasson =
        jsonb.fromJson(PojoArray_JsonMapperImpl.INSTANCE.toJSON(bean), PojoArray.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testPojoArrays_yassonToMapper() {
    PojoArray bean = createPojoArray();
    PojoArray fromMapper = PojoArray_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testPojoArrays_jsonEquality() {
    PojoArray bean = createPojoArray();
    assertJsonEquals(PojoArray_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== Enums ==========

  @Test
  public void testEnums_mapperToYasson() {
    MyBeanWithEnum bean = new MyBeanWithEnum();
    bean.setType(Type.TYPE_ONE);
    MyBeanWithEnum fromYasson =
        jsonb.fromJson(MyBeanWithEnum_JsonMapperImpl.INSTANCE.toJSON(bean), MyBeanWithEnum.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testEnums_yassonToMapper() {
    MyBeanWithEnum bean = new MyBeanWithEnum();
    bean.setType(Type.TYPE_TWO);
    MyBeanWithEnum fromMapper = MyBeanWithEnum_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testEnums_jsonEquality() {
    MyBeanWithEnum bean = new MyBeanWithEnum();
    bean.setType(Type.TYPE_ONE);
    assertJsonEquals(MyBeanWithEnum_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== Collections (List) ==========

  @Test
  public void testList_mapperToYasson() {
    Users users = createUsers();
    Users fromYasson = jsonb.fromJson(Users_JsonMapperImpl.INSTANCE.toJSON(users), Users.class);
    assertEquals(users, fromYasson);
  }

  @Test
  public void testList_yassonToMapper() {
    Users users = createUsers();
    Users fromMapper = Users_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(users));
    assertEquals(users, fromMapper);
  }

  @Test
  public void testList_jsonEquality() {
    Users users = createUsers();
    assertJsonEquals(Users_JsonMapperImpl.INSTANCE.toJSON(users), jsonb.toJson(users));
  }

  @Test
  public void testEmptyList_jsonEquality() {
    Users users = new Users();
    users.setUsers(new ArrayList<>());
    String mapperJson = Users_JsonMapperImpl.INSTANCE.toJSON(users);
    assertEquals("{\"users\":[]}", mapperJson);
    assertJsonEquals(mapperJson, jsonb.toJson(users));
  }

  @Test
  public void testEmptyList_crossRoundTrip() {
    Users users = new Users();
    users.setUsers(new ArrayList<>());
    assertEquals(users, jsonb.fromJson(Users_JsonMapperImpl.INSTANCE.toJSON(users), Users.class));
    assertEquals(users, Users_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(users)));
  }

  // ========== Collections (Set) ==========

  @Test
  public void testSet_mapperToYasson() {
    UsersSet bean = new UsersSet();
    bean.setUsers(new HashSet<>(createUserList()));
    UsersSet fromYasson =
        jsonb.fromJson(UsersSet_JsonMapperImpl.INSTANCE.toJSON(bean), UsersSet.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testSet_yassonToMapper() {
    UsersSet bean = new UsersSet();
    bean.setUsers(new HashSet<>(createUserList()));
    UsersSet fromMapper = UsersSet_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  // ========== Collections (HashSet) ==========

  @Test
  public void testHashSet_mapperToYasson() {
    UsersHashSet bean = new UsersHashSet();
    bean.setUsers(new HashSet<>(createUserList()));
    UsersHashSet fromYasson =
        jsonb.fromJson(UsersHashSet_JsonMapperImpl.INSTANCE.toJSON(bean), UsersHashSet.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testHashSet_yassonToMapper() {
    UsersHashSet bean = new UsersHashSet();
    bean.setUsers(new HashSet<>(createUserList()));
    UsersHashSet fromMapper = UsersHashSet_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  // ========== @JsonbCreator (simple) ==========

  @Test
  public void testCreatorSimple_mapperToYasson() {
    CreatorSimpleBean bean = new CreatorSimpleBean("Alice", 30);
    CreatorSimpleBean fromYasson =
        jsonb.fromJson(
            CreatorSimpleBean_JsonMapperImpl.INSTANCE.toJSON(bean), CreatorSimpleBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testCreatorSimple_yassonToMapper() {
    CreatorSimpleBean bean = new CreatorSimpleBean("Bob", 25);
    CreatorSimpleBean fromMapper =
        CreatorSimpleBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testCreatorSimple_jsonEquality() {
    CreatorSimpleBean bean = new CreatorSimpleBean("Charlie", 35);
    assertJsonEquals(CreatorSimpleBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== @JsonbCreator (boxed types) ==========

  @Test
  public void testCreatorWithBoxed_mapperToYasson() {
    CreatorWithBoxedBean bean = new CreatorWithBoxedBean("label", 10, 9.5, true);
    CreatorWithBoxedBean fromYasson =
        jsonb.fromJson(
            CreatorWithBoxedBean_JsonMapperImpl.INSTANCE.toJSON(bean), CreatorWithBoxedBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testCreatorWithBoxed_yassonToMapper() {
    CreatorWithBoxedBean bean = new CreatorWithBoxedBean("test", 5, 1.1, false);
    CreatorWithBoxedBean fromMapper =
        CreatorWithBoxedBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testCreatorWithBoxed_jsonEquality() {
    CreatorWithBoxedBean bean = new CreatorWithBoxedBean("eq", 7, 2.2, true);
    assertJsonEquals(CreatorWithBoxedBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== @JsonbCreator (mixed final + settable) ==========

  @Test
  public void testCreatorMixed_mapperToYasson() {
    CreatorMixedBean bean = new CreatorMixedBean("name", 1);
    bean.setDescription("desc");
    bean.setEnabled(true);
    CreatorMixedBean fromYasson =
        jsonb.fromJson(
            CreatorMixedBean_JsonMapperImpl.INSTANCE.toJSON(bean), CreatorMixedBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testCreatorMixed_yassonToMapper() {
    CreatorMixedBean bean = new CreatorMixedBean("test", 2);
    bean.setDescription("hello");
    bean.setEnabled(false);
    CreatorMixedBean fromMapper =
        CreatorMixedBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testCreatorMixed_jsonEquality() {
    CreatorMixedBean bean = new CreatorMixedBean("eq", 3);
    bean.setDescription("d");
    bean.setEnabled(true);
    assertJsonEquals(CreatorMixedBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== @JsonbCreator (with enum) ==========

  @Test
  public void testCreatorWithEnum_mapperToYasson() {
    CreatorWithEnumBean bean = new CreatorWithEnumBean("red", CreatorColor.RED);
    CreatorWithEnumBean fromYasson =
        jsonb.fromJson(
            CreatorWithEnumBean_JsonMapperImpl.INSTANCE.toJSON(bean), CreatorWithEnumBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testCreatorWithEnum_yassonToMapper() {
    CreatorWithEnumBean bean = new CreatorWithEnumBean("blue", CreatorColor.BLUE);
    CreatorWithEnumBean fromMapper =
        CreatorWithEnumBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testCreatorWithEnum_jsonEquality() {
    CreatorWithEnumBean bean = new CreatorWithEnumBean("green", CreatorColor.GREEN);
    assertJsonEquals(CreatorWithEnumBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== @JsonbCreator (with nested bean) ==========

  @Test
  public void testCreatorWithNested_mapperToYasson() {
    CreatorInnerBean inner = new CreatorInnerBean();
    inner.setValue("v");
    inner.setNumber(42);
    CreatorWithNestedBean bean = new CreatorWithNestedBean("title", inner);
    CreatorWithNestedBean fromYasson =
        jsonb.fromJson(
            CreatorWithNestedBean_JsonMapperImpl.INSTANCE.toJSON(bean),
            CreatorWithNestedBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testCreatorWithNested_yassonToMapper() {
    CreatorInnerBean inner = new CreatorInnerBean();
    inner.setValue("w");
    inner.setNumber(7);
    CreatorWithNestedBean bean = new CreatorWithNestedBean("t2", inner);
    CreatorWithNestedBean fromMapper =
        CreatorWithNestedBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testCreatorWithNested_jsonEquality() {
    CreatorInnerBean inner = new CreatorInnerBean();
    inner.setValue("eq");
    inner.setNumber(99);
    CreatorWithNestedBean bean = new CreatorWithNestedBean("eq", inner);
    assertJsonEquals(
        CreatorWithNestedBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== @JsonbCreator (static factory) ==========

  @Test
  public void testCreatorStaticFactory_mapperToYasson() {
    CreatorStaticFactoryBean bean = CreatorStaticFactoryBean.create("factory", 100);
    CreatorStaticFactoryBean fromYasson =
        jsonb.fromJson(
            CreatorStaticFactoryBean_JsonMapperImpl.INSTANCE.toJSON(bean),
            CreatorStaticFactoryBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testCreatorStaticFactory_yassonToMapper() {
    CreatorStaticFactoryBean bean = CreatorStaticFactoryBean.create("test", 200);
    CreatorStaticFactoryBean fromMapper =
        CreatorStaticFactoryBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testCreatorStaticFactory_jsonEquality() {
    CreatorStaticFactoryBean bean = CreatorStaticFactoryBean.create("eq", 300);
    assertJsonEquals(
        CreatorStaticFactoryBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== @JsonbProperty (field name mapping) ==========

  @Test
  public void testJsonbProperty_mapperToYasson() {
    org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User bean = createPropertyUser();
    org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User fromYasson =
        jsonb.fromJson(
            org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User_JsonMapperImpl.INSTANCE
                .toJSON(bean),
            org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testJsonbProperty_yassonToMapper() {
    org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User bean = createPropertyUser();
    org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User fromMapper =
        org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User_JsonMapperImpl.INSTANCE
            .fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testJsonbProperty_jsonEquality() {
    org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User bean = createPropertyUser();
    assertJsonEquals(
        org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User_JsonMapperImpl.INSTANCE
            .toJSON(bean),
        jsonb.toJson(bean));
  }

  // ========== @JsonbPropertyOrder ==========

  @Test
  public void testPropertyOrder_mapperToYasson() {
    JsonbPropertyOrderTest.ValueHolder bean =
        new JsonbPropertyOrderTest.ValueHolder("a", "b", "c", "d", "e", "f", "g");
    JsonbPropertyOrderTest.ValueHolder fromYasson =
        jsonb.fromJson(
            JsonbPropertyOrderTest_ValueHolder_JsonMapperImpl.INSTANCE.toJSON(bean),
            JsonbPropertyOrderTest.ValueHolder.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testPropertyOrder_yassonToMapper() {
    JsonbPropertyOrderTest.ValueHolder bean =
        new JsonbPropertyOrderTest.ValueHolder("a", "b", "c", "d", "e", "f", "g");
    JsonbPropertyOrderTest.ValueHolder fromMapper =
        JsonbPropertyOrderTest_ValueHolder_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testPropertyOrder_jsonEquality() {
    JsonbPropertyOrderTest.ValueHolder bean =
        new JsonbPropertyOrderTest.ValueHolder("a", "b", "c", "d", "e", "f", "g");
    assertJsonEquals(
        JsonbPropertyOrderTest_ValueHolder_JsonMapperImpl.INSTANCE.toJSON(bean),
        jsonb.toJson(bean));
  }

  // ========== @JsonbNillable (class-level) ==========

  @Test
  public void testNillable_allNulls_mapperToYasson() {
    NillableBoxedBean bean = new NillableBoxedBean();
    NillableBoxedBean fromYasson =
        jsonb.fromJson(
            NillableBoxedBean_JsonMapperImpl.INSTANCE.toJSON(bean), NillableBoxedBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testNillable_allNulls_yassonToMapper() {
    NillableBoxedBean bean = new NillableBoxedBean();
    NillableBoxedBean fromMapper =
        NillableBoxedBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testNillable_withValues_mapperToYasson() {
    NillableBoxedBean bean = new NillableBoxedBean();
    bean.set_int(1);
    bean.set_long(2L);
    bean.set_double(3.0);
    bean.set_boolean(true);
    bean.set_short((short) 4);
    NillableBoxedBean fromYasson =
        jsonb.fromJson(
            NillableBoxedBean_JsonMapperImpl.INSTANCE.toJSON(bean), NillableBoxedBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testNillable_withValues_yassonToMapper() {
    NillableBoxedBean bean = new NillableBoxedBean();
    bean.set_int(10);
    bean.set_long(20L);
    NillableBoxedBean fromMapper =
        NillableBoxedBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  // ========== @JsonbNillable (nested) ==========

  @Test
  public void testNillableNested_nullInner_mapperToYasson() {
    NillableNestedBean bean = new NillableNestedBean();
    bean.setName("test");
    NillableNestedBean fromYasson =
        jsonb.fromJson(
            NillableNestedBean_JsonMapperImpl.INSTANCE.toJSON(bean), NillableNestedBean.class);
    assertEquals(bean.getName(), fromYasson.getName());
    assertNull(fromYasson.getInner());
  }

  @Test
  public void testNillableNested_withInner_mapperToYasson() {
    NillableNestedBean bean = new NillableNestedBean();
    bean.setName("outer");
    NillableInnerBean inner = new NillableInnerBean();
    inner.setValue("innerVal");
    inner.setNumber(42);
    bean.setInner(inner);
    NillableNestedBean fromYasson =
        jsonb.fromJson(
            NillableNestedBean_JsonMapperImpl.INSTANCE.toJSON(bean), NillableNestedBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testNillableNested_withInner_yassonToMapper() {
    NillableNestedBean bean = new NillableNestedBean();
    bean.setName("outer2");
    NillableInnerBean inner = new NillableInnerBean();
    inner.setValue("v2");
    inner.setNumber(7);
    bean.setInner(inner);
    NillableNestedBean fromMapper =
        NillableNestedBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  // ========== Transient fields ==========

  @Test
  public void testTransient_mapperToYasson() {
    BeanWithTransientFields bean = createBeanWithTransientFields();
    BeanWithTransientFields fromYasson =
        jsonb.fromJson(
            BeanWithTransientFields_JsonMapperImpl.INSTANCE.toJSON(bean),
            BeanWithTransientFields.class);
    assertEquals(bean.getField1(), fromYasson.getField1());
    assertEquals(bean.getField3(), fromYasson.getField3());
  }

  @Test
  public void testTransient_yassonToMapper() {
    BeanWithTransientFields bean = createBeanWithTransientFields();
    BeanWithTransientFields fromMapper =
        BeanWithTransientFields_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean.getField1(), fromMapper.getField1());
    assertEquals(bean.getField3(), fromMapper.getField3());
  }

  @Test
  public void testTransient_jsonEquality() {
    BeanWithTransientFields bean = createBeanWithTransientFields();
    assertJsonEquals(
        BeanWithTransientFields_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== Chained setters ==========

  @Test
  public void testChainedSetters_mapperToYasson() {
    MyBean bean = createChainedBean();
    MyBean fromYasson = jsonb.fromJson(MyBean_JsonMapperImpl.INSTANCE.toJSON(bean), MyBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testChainedSetters_yassonToMapper() {
    MyBean bean = createChainedBean();
    MyBean fromMapper = MyBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testChainedSetters_jsonEquality() {
    MyBean bean = createChainedBean();
    assertJsonEquals(MyBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== Map ==========

  @Test
  public void testMap_mapperToYasson() {
    MapBean bean = MapBeanTest.createBean();
    MapBean fromYasson =
        jsonb.fromJson(MapBean_JsonMapperImpl.INSTANCE.toJSON(bean), MapBean.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testMap_yassonToMapper() {
    MapBean bean = MapBeanTest.createBean();
    MapBean fromMapper = MapBean_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  @Test
  public void testMap_jsonEquality() {
    MapBean bean = MapBeanTest.createBean();
    assertJsonEquals(MapBean_JsonMapperImpl.INSTANCE.toJSON(bean), jsonb.toJson(bean));
  }

  // ========== Explicit null ==========

  @Test
  public void testExplicitNull_sameAsYasson() {
    String json = "{\"name\":null,\"count\":null,\"tags\":null,\"nested\":{\"name\":null}}";
    DefaultsBean fromMapper = DefaultsBean_JsonMapperImpl.INSTANCE.fromJSON(json);
    DefaultsBean fromYasson = jsonb.fromJson(json, DefaultsBean.class);
    assertEquals(fromYasson.getName(), fromMapper.getName());
    assertEquals(fromYasson.getCount(), fromMapper.getCount());
    assertEquals(fromYasson.getTags(), fromMapper.getTags());
    assertEquals(fromYasson.getPrimitive(), fromMapper.getPrimitive());
    assertEquals(fromYasson.getNested().getName(), fromMapper.getNested().getName());
    assertEquals(fromYasson.getNested().getCount(), fromMapper.getNested().getCount());
    assertNull(fromMapper.getName());
  }

  // ========== Polymorphism (concrete base type) ==========

  @Test
  public void testBaseType_mapperToYasson() {
    Garage garage = GarageTest.createGarage();
    Garage fromYasson = jsonb.fromJson(Garage_JsonMapperImpl.INSTANCE.toJSON(garage), Garage.class);
    assertEquals(garage, fromYasson);
  }

  @Test
  public void testBaseType_yassonToMapper() {
    Garage garage = GarageTest.createGarage();
    Garage fromMapper = Garage_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(garage));
    assertEquals(garage, fromMapper);
  }

  @Test
  public void testBaseType_jsonEquality() {
    Garage garage = GarageTest.createGarage();
    assertJsonEquals(Garage_JsonMapperImpl.INSTANCE.toJSON(garage), jsonb.toJson(garage));
  }

  // ========== Records ==========

  @Test
  public void testRecord_mapperToYasson() {
    PersonRecord person = RecordTest.createPerson();
    assertEquals(
        person,
        jsonb.fromJson(PersonRecord_JsonMapperImpl.INSTANCE.toJSON(person), PersonRecord.class));
  }

  @Test
  public void testRecord_yassonToMapper() {
    PersonRecord person = RecordTest.createPerson();
    assertEquals(person, PersonRecord_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(person)));
  }

  @Test
  public void testRecord_jsonEquality() {
    PersonRecord person = RecordTest.createPerson();
    assertJsonEquals(PersonRecord_JsonMapperImpl.INSTANCE.toJSON(person), jsonb.toJson(person));
  }

  @Test
  public void testRecord_missingComponentsSameAsYasson() {
    String json = "{\"first_name\":\"John\"}";
    assertEquals(
        jsonb.fromJson(json, PersonRecord.class),
        PersonRecord_JsonMapperImpl.INSTANCE.fromJSON(json));
  }

  @Test
  public void testRecord_explicitNullSameAsYasson() {
    String json = "{\"first_name\":null,\"active\":null,\"tags\":null,\"address\":null}";
    assertEquals(
        jsonb.fromJson(json, PersonRecord.class),
        PersonRecord_JsonMapperImpl.INSTANCE.fromJSON(json));
  }

  /** Yasson fails on null for a primitive component, the mapper sets the default value. */
  @Test
  public void testRecord_explicitNullForPrimitiveComponent() {
    String json = "{\"age\":null,\"verified\":null}";
    try {
      jsonb.fromJson(json, PersonRecord.class);
      fail("Yasson is expected to fail");
    } catch (JsonbException expected) {
      // Internal error: NullPointerException
    }
    assertEquals(
        new PersonRecord(null, 0, null, false, null, null),
        PersonRecord_JsonMapperImpl.INSTANCE.fromJSON(json));
  }

  // ========== Empty bean ==========

  @Test
  public void testEmptyBean_mapperToYasson() {
    BeanOne bean = new BeanOne();
    BeanOne fromYasson =
        jsonb.fromJson(BeanOne_JsonMapperImpl.INSTANCE.toJSON(bean), BeanOne.class);
    assertEquals(bean, fromYasson);
  }

  @Test
  public void testEmptyBean_yassonToMapper() {
    BeanOne bean = new BeanOne();
    BeanOne fromMapper = BeanOne_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(bean));
    assertEquals(bean, fromMapper);
  }

  // ========== Polymorphism (@JsonbTypeInfo) ==========

  @Test
  public void testSubtype_single_mapperToYasson() {
    Cat cat = new Cat();
    cat.setIsCat(true);
    Cradle cradle = new Cradle();
    cradle.setAnimal(cat);
    Cradle fromYasson = jsonb.fromJson(Cradle_JsonMapperImpl.INSTANCE.toJSON(cradle), Cradle.class);
    assertNotNull(fromYasson.getAnimal());
    assertTrue(fromYasson.getAnimal() instanceof Cat);
    assertEquals(true, ((Cat) fromYasson.getAnimal()).getIsCat());
  }

  @Test
  public void testSubtype_single_yassonToMapper() {
    Dog dog = new Dog();
    dog.setIsDog(true);
    Cradle cradle = new Cradle();
    cradle.setAnimal(dog);
    Cradle fromMapper = Cradle_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(cradle));
    assertNotNull(fromMapper.getAnimal());
    assertTrue(fromMapper.getAnimal() instanceof Dog);
    assertEquals(true, ((Dog) fromMapper.getAnimal()).getIsDog());
  }

  @Test
  public void testSubtype_list_mapperToYasson() {
    Cat cat = new Cat();
    cat.setIsCat(true);
    Dog dog = new Dog();
    dog.setIsDog(false);
    PetShop shop = new PetShop();
    shop.setAnimalList(Arrays.asList(cat, dog));
    PetShop fromYasson =
        jsonb.fromJson(PetShop_JsonMapperImpl.INSTANCE.toJSON(shop), PetShop.class);
    assertNotNull(fromYasson.getAnimalList());
    assertEquals(2, fromYasson.getAnimalList().size());
    assertTrue(fromYasson.getAnimalList().get(0) instanceof Cat);
    assertTrue(fromYasson.getAnimalList().get(1) instanceof Dog);
  }

  @Test
  public void testSubtype_list_yassonToMapper() {
    Cat cat = new Cat();
    cat.setIsCat(false);
    Dog dog = new Dog();
    dog.setIsDog(true);
    PetShop shop = new PetShop();
    shop.setAnimalList(Arrays.asList(dog, cat));
    PetShop fromMapper = PetShop_JsonMapperImpl.INSTANCE.fromJSON(jsonb.toJson(shop));
    assertNotNull(fromMapper.getAnimalList());
    assertEquals(2, fromMapper.getAnimalList().size());
    assertTrue(fromMapper.getAnimalList().get(0) instanceof Dog);
    assertTrue(fromMapper.getAnimalList().get(1) instanceof Cat);
  }

  // ========== Comparison helpers ==========

  /** The documents must be equal including the order of the properties. */
  private void assertJsonEquals(String expected, String actual) {
    JsonObject obj1 = Json.createReader(new StringReader(expected)).readObject();
    JsonObject obj2 = Json.createReader(new StringReader(actual)).readObject();
    assertEquals(obj1, obj2);
    assertSameOrder(obj1, obj2);
  }

  private void assertSameOrder(JsonValue value1, JsonValue value2) {
    if (value1 instanceof JsonObject) {
      JsonObject obj1 = (JsonObject) value1;
      JsonObject obj2 = (JsonObject) value2;
      assertEquals(new ArrayList<>(obj1.keySet()), new ArrayList<>(obj2.keySet()));
      obj1.forEach((key, value) -> assertSameOrder(value, obj2.get(key)));
    } else if (value1 instanceof JsonArray) {
      JsonArray array1 = (JsonArray) value1;
      JsonArray array2 = (JsonArray) value2;
      for (int i = 0; i < array1.size(); i++) {
        assertSameOrder(array1.get(i), array2.get(i));
      }
    }
  }

  // ========== Data helpers ==========

  private BeanOne createBeanOne() {
    BeanOne bean = new BeanOne();
    bean.setName("test");
    bean.setValue("value1");
    return bean;
  }

  private BeanOne createNestedBeanOne() {
    BeanThree beanThree = new BeanThree();
    beanThree.setId("id3");

    BeanTwo beanTwo = new BeanTwo();
    beanTwo.setName("name2");
    beanTwo.setAge(25);
    beanTwo.setAddress("addr2");
    beanTwo.setBeanThree(beanThree);

    BeanOne bean = new BeanOne();
    bean.setName("name1");
    bean.setValue("value1");
    bean.setBeanTwo(beanTwo);
    return bean;
  }

  private Bean createPrimitivesBean() {
    Bean bean = new Bean();
    bean.setName("prim");
    bean.set_int(42);
    bean.set_long(123456789L);
    bean.set_double(3.14);
    bean.set_char('A');
    bean.set_float(1.5f);
    bean.set_boolean(true);
    bean.set_short((short) 7);
    bean.set_string("str");
    return bean;
  }

  private BoxedBean createBoxedBean() {
    BoxedBean bean = new BoxedBean();
    bean.set_int(42);
    bean.set_long(123456789L);
    bean.set_double(3.14);
    bean.set_boolean(true);
    bean.set_short((short) 7);
    return bean;
  }

  private ArrayOfPrimitivesBean createPrimitiveArrayBean() {
    ArrayOfPrimitivesBean bean = new ArrayOfPrimitivesBean();
    bean.set_int(new int[] {1, 2, 3});
    bean.set_long(new long[] {10L, 20L});
    bean.set_double(new double[] {1.1, 2.2});
    bean.set_float(new float[] {3.3f, 4.4f});
    bean.set_boolean(new boolean[] {true, false, true});
    bean.set_short(new short[] {1, 2});
    return bean;
  }

  private ArrayBoxedBean createBoxedArrayBean() {
    ArrayBoxedBean bean = new ArrayBoxedBean();
    bean.set_int(new Integer[] {1, 2, 3});
    bean.set_long(new Long[] {10L, 20L});
    bean.set_double(new Double[] {1.1, 2.2});
    bean.set_boolean(new Boolean[] {true, false});
    bean.set_short(new Short[] {1, 2});
    bean.set_string(new String[] {"a", "b", "c"});
    return bean;
  }

  private PojoArray createPojoArray() {
    BeanOne b1 = new BeanOne();
    b1.setName("first");
    b1.setValue("v1");
    BeanOne b2 = new BeanOne();
    b2.setName("second");
    b2.setValue("v2");
    PojoArray bean = new PojoArray();
    bean.setArr(new BeanOne[] {b1, b2});
    bean.setId("arr-id");
    return bean;
  }

  private List<User> createUserList() {
    User user1 = new User();
    user1.setFirstName("John");
    user1.setSecondName("Doe");
    user1.setIsMarried(true);

    User user2 = new User();
    user2.setFirstName("Jane");
    user2.setSecondName("Smith");
    user2.setIsMarried(false);
    return Arrays.asList(user1, user2);
  }

  private Users createUsers() {
    Users users = new Users();
    users.setUsers(createUserList());
    return users;
  }

  private BeanWithTransientFields createBeanWithTransientFields() {
    BeanWithTransientFields bean = new BeanWithTransientFields();
    bean.setField1("val1");
    bean.setField3("val3");
    return bean;
  }

  private org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User createPropertyUser() {
    org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User user =
        new org.treblereel.gwt.json.mapper.annotations.jsonbproperty.User();
    user.setName("John");
    user.setSurname("Doe");
    user.setEmail("john@test.com");
    user.setScores(new int[] {90, 85, 92});
    user.setFriends(Arrays.asList("Alice", "Bob"));
    user.setProjects(new HashSet<>(Arrays.asList("proj1", "proj2")));
    return user;
  }

  private MyBean createChainedBean() {
    MyBean bean = new MyBean();
    bean.setName("chained");
    bean.setType(5);
    bean.setDescription("desc");
    bean.setTags(new String[] {"a", "b"});
    return bean;
  }
}
