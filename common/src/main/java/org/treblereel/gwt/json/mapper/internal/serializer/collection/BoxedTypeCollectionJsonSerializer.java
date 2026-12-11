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

package org.treblereel.gwt.json.mapper.internal.serializer.collection;

import jakarta.json.bind.serializer.SerializationContext;
import jakarta.json.stream.JsonGenerator;
import java.util.Collection;
import org.treblereel.gwt.json.mapper.internal.serializer.JsonSerializer;

public class BoxedTypeCollectionJsonSerializer<T> extends JsonSerializer<Collection<T>> {

  protected final JsonSerializer<T> serializer;

  public BoxedTypeCollectionJsonSerializer(JsonSerializer<T> serializer) {
    this.serializer = serializer;
  }

  @Override
  public void serialize(
      Collection<T> collection,
      String property,
      JsonGenerator generator,
      SerializationContext ctx) {
    // an empty collection is written as [], as JSON-B does
    if (collection != null) {
      JsonGenerator builder = generator.writeStartArray(property);
      for (T obj : collection) {
        serializer.serialize(obj, builder, ctx);
      }
      builder.writeEnd();
    }
  }

  @Override
  public void serialize(Collection<T> obj, JsonGenerator generator, SerializationContext ctx) {
    throw new UnsupportedOperationException();
  }
}
