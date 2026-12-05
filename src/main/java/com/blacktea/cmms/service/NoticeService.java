package com.blacktea.cmms.service;

import com.blacktea.cmms.entity.Notice;
import com.blacktea.cmms.repository.NoticeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class NoticeService {

    private final NoticeRepository noticeRepository;

    public List<Notice> getAllNotices() {
        return noticeRepository.findAllByOrderByPublishTimeDesc();
    }
}
