package com.example.aispringboot.controller;

import cn.hutool.json.JSONUtil;

import com.example.aispringboot.AiService.PsychologicalSupportService;
import com.example.aispringboot.DTO.command.ConsultationSessionCreateDTO;
import com.example.aispringboot.DTO.command.ConsultationStreamDTO;
import com.example.aispringboot.common.Result;
import com.example.aispringboot.service.ConsultationEmotionService;
import com.example.aispringboot.service.ConsultationSessionService;
import com.example.aispringboot.service.CurrentUser;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/psychological-chat")
public class PsychologicalChat {

    private final PsychologicalSupportService psychologicalSupportService;
    private final ConsultationSessionService consultationSessionService;
    private final CurrentUser currentUser;
    private final ConsultationEmotionService consultationEmotionService;

    public PsychologicalChat(
            PsychologicalSupportService psychologicalSupportService,
            ConsultationSessionService consultationSessionService,
            CurrentUser currentUser,
            ConsultationEmotionService consultationEmotionService) {
        this.psychologicalSupportService = psychologicalSupportService;
        this.consultationSessionService = consultationSessionService;
        this.currentUser = currentUser;
        this.consultationEmotionService = consultationEmotionService;
    }

    // 创建聊天会话
    @PostMapping("/session/start")
    public Result<?> start(@Valid @RequestBody ConsultationSessionCreateDTO commandDTO) {
        return Result.ok(psychologicalSupportService.startSession(currentUser.id(), commandDTO));
    }

    // 分页获取会话列表
    @GetMapping("/sessions")
    public Result<?> page(@RequestParam Map<String, String> params) {
        return Result.ok(consultationSessionService.page(params));
    }

    // 获取指定会话的历史消息
    @GetMapping("/sessions/{id}/messages")
    public Result<?> messages(@PathVariable String id) {
        return Result.ok(
                consultationSessionService.messages(
                        ConsultationSessionService.parseId(id),
                        currentUser.id(),
                        currentUser.isAdmin()));
    }

    // 删除指定会话
    @DeleteMapping("/sessions/{id}")
    public Result<?> delete(@PathVariable String id) {
        consultationSessionService.delete(ConsultationSessionService.parseId(id));
        return Result.ok();
    }

    // 读取会话情绪分析，没有有效缓存时重新分析
    @GetMapping("/session/{id}/emotion")
    public Result<?> emotion(@PathVariable String id) {
        long sessionId = ConsultationSessionService.parseId(id);
        return Result.ok(
                consultationEmotionService.analyze(
                        sessionId, currentUser.id(), currentUser.isAdmin()));
    }

    // 通过SSE逐段返回回复，并发送完成或错误事件
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    //TEXT_EVENT_STREAM_VALUE 表示响应使用 SSE（Server-Sent Events） 格式。
    //Flux<ServerSentEvent<String>> 可以理解为：
    //服务器会陆续发送很多个事件，而不是只发送一个结果。
    public Flux<ServerSentEvent<String>> stream(
            @Valid @RequestBody ConsultationStreamDTO commandDTO) {
        return psychologicalSupportService
                .streamPsychologicalChat(
                        commandDTO.getSessionId(), commandDTO.getUserMessage(), currentUser.id())
                .map(part -> event("message", Result.ok(Map.of("content", part, "type", "normal"))))
                .concatWith(Flux.just(event("done", Map.of())))
                .onErrorResume(
                        error ->
                                Flux.just(
                                        event(
                                                "error",
                                                Result.error(
                                                        "AI回复失败，请检查模型服务配置或稍后重试", "502", null))));
    }

    // 统一构建SSE事件的数据格式
    private ServerSentEvent<String> event(String name, Object value) {
        return ServerSentEvent.<String>builder()
                .event(name)
                .data(JSONUtil.toJsonStr(value))
                .build();
    }
}
