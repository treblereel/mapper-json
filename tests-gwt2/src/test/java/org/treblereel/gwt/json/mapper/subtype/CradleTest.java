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

import com.google.gwt.junit.client.GWTTestCase;

public class CradleTest extends GWTTestCase {

  @Override
  public String getModuleName() {
    return "org.treblereel.gwt.json.mapper.MapperTest";
  }

  private final Cradle_JsonMapperImpl mapper = Cradle_JsonMapperImpl.INSTANCE;

  public void test() {
    Cradle cradle = new Cradle();
    Cat cat = new Cat();
    cat.setIsCat(true);
    cradle.setAnimal(cat);

    Cradle cradle1 = mapper.fromJSON(mapper.toJSON(cradle));
    assertEquals(cradle, cradle1);
    assertEquals(mapper.toJSON(cradle), mapper.toJSON(cradle1));
  }
}
