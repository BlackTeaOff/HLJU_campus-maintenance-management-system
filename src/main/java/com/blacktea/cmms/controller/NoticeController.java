package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.Result;
import com.blacktea.cmms.dto.request.NoticeRequest;
import com.blacktea.cmms.entity.Notice;
import com.blacktea.cmms.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/notices")
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping("/all")
    public Result<List<Notice>> getAllNotices() {
        return Result.success(noticeService.getAllNotices());
    }

    @PostMapping("/post")
    public Result<Void> postNotice(@RequestBody NoticeRequest notice) {
        noticeService.postNotice(notice);
        return Result.success();
    }

    @PostMapping("/{noticeId}/update")
    public Result<Void> updateNotice(@PathVariable Integer noticeId, @RequestBody NoticeRequest notice) {
        noticeService.updateNotice(noticeId, notice);
        return Result.success();
    }

    @DeleteMapping("/{noticeId}/delete")
    public Result<Void> deleteNotice(@PathVariable Integer noticeId) {
        noticeService.deleteNotice(noticeId);
        return Result.success();
    }
}
