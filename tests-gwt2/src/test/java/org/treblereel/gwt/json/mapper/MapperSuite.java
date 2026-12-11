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

package org.treblereel.gwt.json.mapper;

import com.google.gwt.junit.tools.GWTTestSuite;
import junit.framework.Test;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorMixedBeanTest;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorSimpleBeanTest;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorStaticFactoryBeanTest;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithBoxedBeanTest;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithCollectionsBeanTest;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithEnumBeanTest;
import org.treblereel.gwt.json.mapper.annotations.creator.CreatorWithNestedBeanTest;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.ArrayCustomSerTest;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.BeanWithTypeSerializerTest;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.DataBeanTest;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.StringOnArrayTest;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.StringOrObjectCustomSerTest;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.abstr.BeanWithAbstrPropertyTest;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.abstr.BeanWithAbstrPropertyTest2;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.iface.BeanWithIfacePropertyTest;
import org.treblereel.gwt.json.mapper.annotations.customserdeser.iface.BeanWithIfacePropertyTest2;
import org.treblereel.gwt.json.mapper.annotations.jsonbproperty.UserTest;
import org.treblereel.gwt.json.mapper.annotations.jsonmappers.ExternalCollectionsBeanTest;
import org.treblereel.gwt.json.mapper.annotations.jsonmappers.ExternalEnumBeanTest;
import org.treblereel.gwt.json.mapper.annotations.jsonmappers.ExternalSimpleBeanTest;
import org.treblereel.gwt.json.mapper.annotations.jsonmappers.ExternalWithNestedBeanTest;
import org.treblereel.gwt.json.mapper.annotations.jsonmappers.packagelevel.PackageExternalBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableArraysBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableBoxedBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableCollectionsBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableEnumBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableFieldLevelBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableNestedBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillableOverrideBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.NillablePrimitivesBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.packagelevel.PackageNillableBeanTest;
import org.treblereel.gwt.json.mapper.annotations.nillable.packagelevel.PackageNillableOverrideBeanTest;
import org.treblereel.gwt.json.mapper.annotations.propertyorder.JsonbPropertyOrderTest;
import org.treblereel.gwt.json.mapper.array.ArrayBoxedBeanTest;
import org.treblereel.gwt.json.mapper.array.ArrayOfPrimitivesBeanTest;
import org.treblereel.gwt.json.mapper.array.PojoArrayTest;
import org.treblereel.gwt.json.mapper.bignumber.BigNumberBeanTest;
import org.treblereel.gwt.json.mapper.boxed.BoxedBeanTest;
import org.treblereel.gwt.json.mapper.chainedsetters.MyBeanTest;
import org.treblereel.gwt.json.mapper.collections.list.BoxedTypesTest;
import org.treblereel.gwt.json.mapper.collections.list.UsersTest;
import org.treblereel.gwt.json.mapper.collections.set.HashSetTest;
import org.treblereel.gwt.json.mapper.collections.set.SetTest;
import org.treblereel.gwt.json.mapper.collections.set.SortedSetTest;
import org.treblereel.gwt.json.mapper.collections.set.TreeSetTest;
import org.treblereel.gwt.json.mapper.cornercases.UnexpectedJsonValueTest;
import org.treblereel.gwt.json.mapper.enums.MyBeanWithEnumTest;
import org.treblereel.gwt.json.mapper.inheritance.ChildBeanTest;
import org.treblereel.gwt.json.mapper.inner.InnerClassTest;
import org.treblereel.gwt.json.mapper.map.MapAdvancedBeanTest;
import org.treblereel.gwt.json.mapper.map.MapBeanTest;
import org.treblereel.gwt.json.mapper.nulls.DefaultsBeanTest;
import org.treblereel.gwt.json.mapper.pojos.PojosTest;
import org.treblereel.gwt.json.mapper.primitives.BeanTest;
import org.treblereel.gwt.json.mapper.primitives.BooleanGetterSetterTest;
import org.treblereel.gwt.json.mapper.records.RecordLanguageTest;
import org.treblereel.gwt.json.mapper.records.RecordTest;
import org.treblereel.gwt.json.mapper.subtype.CradleTest;
import org.treblereel.gwt.json.mapper.subtype.GarageTest;
import org.treblereel.gwt.json.mapper.subtype.PetShopArrayTest;
import org.treblereel.gwt.json.mapper.subtype.PetShopTest;
import org.treblereel.gwt.json.mapper.transitive.BeanWithTransientFieldsTest;

public class MapperSuite {

  public static Test suite() {
    GWTTestSuite suite = new GWTTestSuite("JSON Mapper test suite");

    // annotations.creator
    suite.addTestSuite(CreatorMixedBeanTest.class);
    suite.addTestSuite(CreatorSimpleBeanTest.class);
    suite.addTestSuite(CreatorStaticFactoryBeanTest.class);
    suite.addTestSuite(CreatorWithBoxedBeanTest.class);
    suite.addTestSuite(CreatorWithEnumBeanTest.class);
    suite.addTestSuite(CreatorWithNestedBeanTest.class);
    suite.addTestSuite(CreatorWithCollectionsBeanTest.class);

    // annotations.customserdeser
    suite.addTestSuite(ArrayCustomSerTest.class);
    suite.addTestSuite(BeanWithTypeSerializerTest.class);
    suite.addTestSuite(DataBeanTest.class);
    suite.addTestSuite(StringOnArrayTest.class);
    suite.addTestSuite(StringOrObjectCustomSerTest.class);
    suite.addTestSuite(BeanWithAbstrPropertyTest.class);
    suite.addTestSuite(BeanWithAbstrPropertyTest2.class);
    suite.addTestSuite(BeanWithIfacePropertyTest.class);
    suite.addTestSuite(BeanWithIfacePropertyTest2.class);

    // annotations.jsonbproperty
    suite.addTestSuite(UserTest.class);

    // annotations.jsonmappers
    suite.addTestSuite(ExternalCollectionsBeanTest.class);
    suite.addTestSuite(ExternalEnumBeanTest.class);
    suite.addTestSuite(ExternalSimpleBeanTest.class);
    suite.addTestSuite(ExternalWithNestedBeanTest.class);
    suite.addTestSuite(PackageExternalBeanTest.class);

    // annotations.nillable
    suite.addTestSuite(NillableArraysBeanTest.class);
    suite.addTestSuite(NillableBoxedBeanTest.class);
    suite.addTestSuite(NillableCollectionsBeanTest.class);
    suite.addTestSuite(NillableEnumBeanTest.class);
    suite.addTestSuite(NillableFieldLevelBeanTest.class);
    suite.addTestSuite(NillableNestedBeanTest.class);
    suite.addTestSuite(NillableOverrideBeanTest.class);
    suite.addTestSuite(NillablePrimitivesBeanTest.class);
    suite.addTestSuite(PackageNillableBeanTest.class);
    suite.addTestSuite(PackageNillableOverrideBeanTest.class);

    // annotations.propertyorder
    suite.addTestSuite(JsonbPropertyOrderTest.class);

    // array
    suite.addTestSuite(ArrayBoxedBeanTest.class);
    suite.addTestSuite(ArrayOfPrimitivesBeanTest.class);
    suite.addTestSuite(PojoArrayTest.class);

    // bignumber
    suite.addTestSuite(BigNumberBeanTest.class);

    // boxed
    suite.addTestSuite(BoxedBeanTest.class);

    // chainedsetters
    suite.addTestSuite(MyBeanTest.class);

    // collections
    suite.addTestSuite(BoxedTypesTest.class);
    suite.addTestSuite(UsersTest.class);
    suite.addTestSuite(HashSetTest.class);
    suite.addTestSuite(SetTest.class);
    suite.addTestSuite(SortedSetTest.class);
    suite.addTestSuite(TreeSetTest.class);

    // cornercases
    suite.addTestSuite(UnexpectedJsonValueTest.class);

    // enums
    suite.addTestSuite(MyBeanWithEnumTest.class);

    // inheritance
    suite.addTestSuite(ChildBeanTest.class);

    // inner
    suite.addTestSuite(InnerClassTest.class);

    // map
    suite.addTestSuite(MapAdvancedBeanTest.class);
    suite.addTestSuite(MapBeanTest.class);

    // pojos
    suite.addTestSuite(PojosTest.class);

    // primitives
    suite.addTestSuite(BeanTest.class);
    suite.addTestSuite(BooleanGetterSetterTest.class);

    // explicit null
    suite.addTestSuite(DefaultsBeanTest.class);

    // records
    suite.addTestSuite(RecordLanguageTest.class);
    suite.addTestSuite(RecordTest.class);

    // subtype
    suite.addTestSuite(CradleTest.class);
    suite.addTestSuite(GarageTest.class);
    suite.addTestSuite(PetShopArrayTest.class);
    suite.addTestSuite(PetShopTest.class);

    // transitive
    suite.addTestSuite(BeanWithTransientFieldsTest.class);

    return suite;
  }
}
