package com.campus.repair.service;

import com.campus.repair.entity.BizAiLog;
import com.campus.repair.mapper.BizAiLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * 百度 AI 服务封装。未配置真实 key 时返回模拟数据，方便演示。
 */
@Slf4j
@Service
public class BaiduAiService {

    @Value("${app.baidu-ai.enabled:false}") private boolean enabled;
    @Autowired private BizAiLogMapper aiLogMapper;

    private static final List<String> MOCK_OBJECTS = Arrays.asList(
            "灯具", "空调", "马桶", "水管", "插座", "门锁", "床架", "椅子", "窗户", "热水器", "网络设备", "水龙头");

    /**
     * 图像识别：根据图片返回设备类型
     */
    public String recognizeImage(Long userId, String imgUrl) {
        long start = System.currentTimeMillis();
        String result;
        try {
            if (enabled) {
                // TODO: 真实调用百度 AI
                result = mockPick();
            } else {
                result = mockPick();
            }
            saveLog(userId, "IMAGE", imgUrl, result, 1, start);
            return result;
        } catch (Exception e) {
            saveLog(userId, "IMAGE", imgUrl, e.getMessage(), 0, start);
            return "未知";
        }
    }

    /**
     * 文本分类：根据描述返回关键词
     */
    public String classifyText(Long userId, String text) {
        long start = System.currentTimeMillis();
        String result = mockClassify(text);
        saveLog(userId, "NLP", text, result, 1, start);
        return result;
    }

    private String mockPick() {
        return MOCK_OBJECTS.get(new Random().nextInt(MOCK_OBJECTS.size()));
    }

    private String mockClassify(String text) {
        if (text == null) return "其他";
        if (text.contains("灯") || text.contains("亮")) return "灯具";
        if (text.contains("水") || text.contains("漏")) return "水管";
        if (text.contains("空调") || text.contains("制冷")) return "空调";
        if (text.contains("网络") || text.contains("WiFi") || text.contains("断网")) return "网络";
        if (text.contains("门") || text.contains("锁")) return "门锁";
        if (text.contains("窗")) return "窗户";
        if (text.contains("床") || text.contains("椅")) return "家具";
        if (text.contains("马桶")) return "马桶";
        return "其他";
    }

    private void saveLog(Long userId, String type, String req, String resp, int success, long start) {
        BizAiLog l = new BizAiLog();
        l.setApiType(type); l.setUserId(userId);
        l.setRequestMsg(req); l.setResponseMsg(resp);
        l.setSuccess(success); l.setCostMs((int)(System.currentTimeMillis() - start));
        try { aiLogMapper.insert(l); } catch (Exception ignore) {}
    }
}
