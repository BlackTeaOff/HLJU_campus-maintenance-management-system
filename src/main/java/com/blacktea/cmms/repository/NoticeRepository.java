package com.blacktea.cmms.repository;

import com.blacktea.cmms.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Integer> {

    // 查询所有公告
    List<Notice> findAllByOrderByPublishTimeDesc();
}
