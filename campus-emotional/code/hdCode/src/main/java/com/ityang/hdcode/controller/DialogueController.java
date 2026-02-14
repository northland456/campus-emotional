package com.ityang.hdcode.controller;

import com.ityang.hdcode.dto.request.DialogueRequest;
import com.ityang.hdcode.dto.response.ApiResponse;
import com.ityang.hdcode.service.DialogueService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@RestController
@RequestMapping("/api/v1/dialogue")
@Api(tags = "智能对话")
@Validated
public class DialogueController {

    @Autowired
    private DialogueService dialogueService;

    @PostMapping("/chat")
    @ApiOperation("通用对话接口")
    public ApiResponse<?> chat(@RequestBody @Valid DialogueRequest request) {
        return ApiResponse.success(dialogueService.processDialogue(request));
    }

    @GetMapping("/scenes")
    @ApiOperation("获取所有场景类型")
    public ApiResponse<?> getAllScenes() {
        return ApiResponse.success(dialogueService.getAllSceneTypes());
    }

    @GetMapping("/history/{userId}")
    @ApiOperation("获取对话历史")
    public ApiResponse<?> getDialogueHistory(
            @PathVariable String userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(
                dialogueService.getDialogueHistory(userId, page, size));
    }

    @PostMapping("/voice")
    @ApiOperation("语音对话接口")
    public ApiResponse<?> voiceChat(
            @RequestParam String userId,
            @RequestParam String audioBase64,
            @RequestParam(required = false) String location) {
        return ApiResponse.success(
                dialogueService.processVoiceDialogue(userId, audioBase64, location));
    }
}