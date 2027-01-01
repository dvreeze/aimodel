/*
 * Copyright 2027-2027 Chris de Vreeze
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.cdevreeze.aimodel.data;

import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Book data. Most record components are nullable, because they tend to be unknown by the LLM.
 *
 * @author Chris de Vreeze
 */
public record Book(
        @Nullable String isbn10,
        @Nullable String isbn13,
        String title,
        @Nullable List<String> authors,
        @Nullable String language,
        @Nullable String publisher,
        @Nullable LocalDate publicationDate,
        @Nullable String edition,
        @Nullable String summary
) {

    public Book {
        authors = Optional.ofNullable(authors).map(List::copyOf).orElse(List.of()); // Immutable List
    }
}
