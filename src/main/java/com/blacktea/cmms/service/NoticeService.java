package com.blacktea.cmms.service;

import com.blacktea.cmms.common.BusinessException;
import com.blacktea.cmms.common.UserContext;
import com.blacktea.cmms.dto.request.NoticeRequest;
import com.blacktea.cmms.entity.Notice;
import com.blacktea.cmms.entity.SysUser;
import com.blacktea.cmms.repository.NoticeRepository;
import com.blacktea.cmms.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final SysUserRepository sysUserRepository;

    public List<Notice> getAllNotices() {
        return noticeRepository.findAllByOrderByPublishTimeDesc();
    }

    @Transactional
    public void postNotice(NoticeRequest notice) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (notice.title() == null || notice.title().isBlank()) {
            throw new BusinessException("标题不能为空");
        }

        if (notice.content() == null || notice.content().isBlank()) {
            throw new BusinessException("内容不能为空");
        }

        Notice not = new Notice();
        not.setTitle(notice.title());
        not.setContent(notice.content());
        noticeRepository.save(not);
    }

    @Transactional
    public void updateNotice(Integer noticeId, NoticeRequest notice) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (noticeId == null) throw new BusinessException("公告 Id 不能为空");

        if (notice.title() == null || notice.title().isBlank()) {
            throw new BusinessException("标题不能为空");
        }

        if (notice.content() == null || notice.content().isBlank()) {
            throw new BusinessException("内容不能为空");
        }

        Optional<Notice> optNotice = noticeRepository.findById(noticeId);
        if (optNotice.isEmpty()) throw new BusinessException("公告不存在");
        Notice not = optNotice.get();

        not.setTitle(notice.title());
        not.setContent(notice.content());
    }

    @Transactional
    public void deleteNotice(Integer noticeId) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (noticeId == null) throw new BusinessException("公告 Id 不能为空");

        if (!noticeRepository.existsById(noticeId)) throw new BusinessException("公告不存在");

        noticeRepository.deleteById(noticeId);
    }
}
