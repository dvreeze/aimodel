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

import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * Simple chat controller using an Ollama chat client.
 *
 * @author Chris de Vreeze
 */
@RestController
@RequestMapping("/ollama")
public class SimpleOllamaChatController {

    private final ChatClient chatClient;

    public SimpleOllamaChatController(@Qualifier("ollamaChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping(value = "/prompt", produces = MediaType.APPLICATION_JSON_VALUE)
    public @Nullable ChatResponse prompt(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .chatResponse();
    }

    @GetMapping(value = "/stream", produces = MediaType.APPLICATION_JSON_VALUE)
    public @Nullable Flux<ChatResponse> promptReactively(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .chatResponse();
    }

    @GetMapping(value = "/pl/prompt", produces = MediaType.APPLICATION_JSON_VALUE)
    public @Nullable ChatResponse promptAboutProgramming(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .system(getSystemMessageForDeveloperRole())
                .call()
                .chatResponse();
    }

    @GetMapping(value = "/pl/stream", produces = MediaType.APPLICATION_JSON_VALUE)
    public @Nullable Flux<ChatResponse> promptAboutProgrammingReactively(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .system(getSystemMessageForDeveloperRole())
                .stream()
                .chatResponse();
    }

    private static String getSystemMessageForDeveloperRole() {
        return """
                You are a senior programmer with broad and deep knowledge of most popular programming
                languages. You ONLY respond to questions about the topic of programming languages.
                """;
    }
}
