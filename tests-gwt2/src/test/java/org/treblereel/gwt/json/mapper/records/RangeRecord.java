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

import jakarta.json.bind.annotation.JsonbCreator;
import jakarta.json.bind.annotation.JsonbProperty;
import org.treblereel.gwt.json.mapper.annotation.JSONMapper;

/** A compact constructor that validates and an explicit creator that wins over it. */
@JSONMapper
public record RangeRecord(int from, int to) {

  public RangeRecord {
    if (from > to) {
      throw new IllegalArgumentException("from > to");
    }
  }

  @JsonbCreator
  public static RangeRecord of(@JsonbProperty("from") int from, @JsonbProperty("to") int to) {
    return new RangeRecord(from, to + 1);
  }
}
