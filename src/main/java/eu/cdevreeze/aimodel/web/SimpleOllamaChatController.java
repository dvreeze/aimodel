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

package eu.cdevreeze.aimodel.web;

import eu.cdevreeze.aimodel.data.BookList;
import eu.cdevreeze.aimodel.tools.DateTimeTools;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple chat controller using an Ollama chat client.
 * <p>
 * This REST controller shows several Spring AI features, such as support for multiple chat clients,
 * the use of system messages, prompt templates, structured output, etc.
 *
 * @author Chris de Vreeze
 */
@RestController
@RequestMapping("/ollama")
public class SimpleOllamaChatController {

    // TODO Multimodality (images/sound), chat memory/session, prompt sanitization, prompt stuffing, RAG

    private final ChatClient chatClient;

    public SimpleOllamaChatController(@Qualifier("ollamaChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    // Note: If instead of invoking method "call" we would invoke method "stream",
    // the result type would be a (reactive) "reactor.core.publisher.Flux" of "ChatResponse" instances.

    @GetMapping(value = "/prompt", produces = MediaType.APPLICATION_JSON_VALUE)
    public @Nullable ChatResponse prompt(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .tools(new DateTimeTools())
                .call()
                .chatResponse();
    }

    @GetMapping(value = "/pl/prompt", produces = MediaType.APPLICATION_JSON_VALUE)
    public @Nullable ChatResponse promptAboutProgramming(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .system(getSystemMessageForDeveloperRole())
                .tools(new DateTimeTools())
                .call()
                .chatResponse();
    }

    @GetMapping(value = "/books", produces = MediaType.APPLICATION_JSON_VALUE)
    public @Nullable BookList findBooks(@RequestParam String topic) {
        return chatClient.prompt()
                .user(u ->
                        u.text("Find some highly rated books on the following topic: {topic}")
                                .param("topic", topic)
                )
                .templateRenderer(StTemplateRenderer.builder().startDelimiterToken('{').endDelimiterToken('}').build())
                .call()
                .entity(
                        BookList.class,
                        spec -> spec.useProviderStructuredOutput().validateSchema()
                );
    }

    @GetMapping(value = "/pl/books", produces = MediaType.APPLICATION_JSON_VALUE)
    public @Nullable BookList findBooksAboutProgramming(@RequestParam String topic) {
        return chatClient.prompt()
                .user(u ->
                        u.text("Find some highly rated books on the following programming topic: {topic}")
                                .param("topic", topic)
                )
                .system(getSystemMessageForProgrammingExpert())
                .templateRenderer(StTemplateRenderer.builder().startDelimiterToken('{').endDelimiterToken('}').build())
                .call()
                .entity(
                        BookList.class,
                        spec -> spec.useProviderStructuredOutput().validateSchema()
                );
    }

    @GetMapping(value = "/pl/books-unstructured", produces = MediaType.APPLICATION_JSON_VALUE)
    public @Nullable ChatResponse findBooksAboutProgrammingUnstructured(@RequestParam String topic) {
        return chatClient.prompt()
                .user(u ->
                        u.text("Find some highly rated books on the following programming topic: {topic}")
                                .param("topic", topic)
                )
                .system(getSystemMessageForProgrammingExpert())
                .templateRenderer(StTemplateRenderer.builder().startDelimiterToken('{').endDelimiterToken('}').build())
                .call()
                .chatResponse();
    }

    private static String getSystemMessageForDeveloperRole() {
        return """
                You are a senior programmer with broad and deep knowledge of most popular programming
                languages. You ONLY respond to questions about the topic of programming languages.
                """;
    }

    private static String getSystemMessageForProgrammingExpert() {
        return """
                You are an expert in programming and programming languages.
                You ONLY search for books within the context of computer programming.
                
                If you are unsure about a certain output, leave it out. Do not guess.
                
                Prefer recent books over relatively old books if the topic has evolved a lot and
                more recent good books have been written about the same topic. For example, Scala 3 is
                now more relevant than Scala 2. As an other example, Java 17+ is far more relevant than
                pre-17 Java. Having said that, some books are somewhat timeless, such as Effective Java,
                3rd Edition, by Joshua Bloch.
                """;
    }
}
