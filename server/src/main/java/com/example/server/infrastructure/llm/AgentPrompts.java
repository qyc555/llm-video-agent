package com.example.server.infrastructure.llm;

import com.example.server.domain.agent.AgentState;
import com.example.server.domain.agent.AnalysisResult;
import com.example.server.domain.context.VideoContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Agent 各角色的 Prompt 模板集中处。
 *
 * <p>把所有模型提示词从调用逻辑中剥离，调整提示词或为某角色增加上下文信息时只改这里，
 * 不必触碰重试、超时、预算等基础设施代码；也便于为不同角色/模式做 prompt 回归对比。
 */
@Component
public class AgentPrompts {

    private final ObjectMapper objectMapper;

    public AgentPrompts(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String plan(VideoContext context, String modeInstruction) {
        return """
                你是 Video Agent 的 Planner。理解用户目标，并拆成 1 到 5 个可执行任务。
                任务必须能够仅依靠 VideoContext 中的 ASR、OCR 和时间戳证据完成。
                任务按执行顺序排列，每项只描述一个可验证的分析动作。
                只返回 JSON：
                {
                  "understoodGoal": "对用户目标的明确理解",
                  "tasks": ["任务1", "任务2", "任务3"]
                }
                VideoContext:
                """ + json(context)
                + modeSuffix("本次分析模式的额外拆解要求：", modeInstruction);
    }

    public String replan(VideoContext context,
                         AgentState.AgentPlan currentPlan,
                         AgentState.CriticResult critique,
                         String modeInstruction) {
        return """
                你是 Video Agent 的 Planner。Critic 发现当前计划遗漏了用户要求，请修订计划。
                保留仍然有效的任务，只补充或调整遗漏部分，最终保持 1 到 5 个有序、可验证的任务。
                任务必须能够仅依靠 VideoContext 中的 ASR、OCR 和时间戳证据完成。
                只返回 JSON：
                {
                  "understoodGoal": "修订后对用户目标的明确理解",
                  "tasks": ["任务1", "任务2", "任务3"]
                }
                CurrentPlan:
                """ + json(currentPlan) + """

                Critic:
                """ + json(critique) + """

                VideoContext:
                """ + json(context)
                + modeSuffix("本次分析模式的额外拆解要求：", modeInstruction);
    }

    public String repairPlan(VideoContext context,
                             AgentState.AgentPlan invalidPlan,
                             String modeInstruction) {
        return """
                你是 Video Agent 的 Planner。上一份计划 JSON 可以解析，但业务结构不完整。
                请补全目标理解，并输出 1 到 5 个非空、按顺序执行、可由当前 VideoContext 验证的任务。
                只返回 JSON：
                {
                  "understoodGoal": "对用户目标的明确理解",
                  "tasks": ["任务1", "任务2"]
                }
                InvalidPlan:
                """ + json(invalidPlan) + """

                VideoContext:
                """ + json(context)
                + modeSuffix("本次分析模式的额外拆解要求：", modeInstruction);
    }

    public String planRetrieval(String goal) {
        return """
                你是 Video Agent 的检索规划器。把用户目标改写成适合检索长视频证据的查询。
                semanticQuery 用于检索语音、摘要和上下文语义。
                keywords 保留人物、概念、事件和专有名词。
                visualKeywords 只保留可能出现在字幕、PPT、代码或画面文字中的词；没有则返回空数组。
                不回答用户问题，只返回 JSON：
                {
                  "semanticQuery": "完整、明确的检索语句",
                  "keywords": ["关键词"],
                  "visualKeywords": ["画面文字关键词"]
                }
                用户目标：
                """ + goal;
    }

    public String classifyMode(String goal) {
        return """
                你是 Video Agent 的意图路由器。根据用户的分析目标,判断最适合的分析模式。
                可选模式(mode 字段必须原样返回下列英文名之一):
                - GENERAL:通用理解,产出结论、时间戳证据与建议。适合宽泛的"看懂/总结这个视频"。
                - LEARNING:学习复习,产出知识点大纲、重点难点、自测题、易错点。适合"学习/复习/做笔记/讲解知识点"。
                - REVIEW:内容审查,产出逻辑漏洞、夸大表述、遗漏点、存疑结论。适合"审查/找问题/挑错/核查观点是否站得住"。
                - CREATION:内容创作,产出爆点片段、备选标题、简介、口播脚本。适合"剪辑/做短视频/写文案/二次创作"。
                判断依据是用户目标的真实意图,而非字面关键词;无法明确归类时一律返回 GENERAL。
                只返回 JSON:
                {
                  "mode": "GENERAL",
                  "reason": "一句话说明为什么选这个模式,不超过 40 字"
                }
                用户目标:
                """ + goal;
    }

    public String summarizeChunk(List<VideoContext.VideoSegment> segments) {
        return """
                压缩以下五分钟视频片段，保留人物、事件、观点、结论以及重要 OCR 信息。
                只返回 JSON：
                {
                  "segmentSummary": "不超过 200 字的片段摘要",
                  "keywords": ["关键词1", "关键词2", "关键词3"]
                }
                原始片段：
                """ + json(segments);
    }

    public String execute(VideoContext context,
                          AgentState.AgentPlan plan,
                          AgentState.CriticResult previousCritique,
                          String modeInstruction) {
        return """
                你是 Video Agent 的 Executor。按照计划分析 VideoContext 并生成结构化产物。
                逐项执行 Plan 中的任务，最终产物必须覆盖全部任务。
                conclusions 中的每条结论都必须至少绑定一条真实证据。
                evidence.claim 必须原样复制它所支持的 conclusion，timestampMs 必须落在原始片段内，source 只能是 ASR、OCR 或 ASR+OCR。
                不得使用视频上下文之外的事实。
                如果存在 Critic 反馈，只修正被指出的问题，并保留已经核验通过的结论和证据。

                只返回 JSON：
                {
                  "title": "产物标题",
                  "conclusions": ["结论"],
                  "evidence": [
                    {"timestampMs": 120000, "source": "ASR", "content": "原始证据内容", "claim": "结论"}
                  ],
                  "suggestions": ["建议"]
                }

                Plan:
                """ + json(plan) + """

                PreviousCritique:
                """ + json(previousCritique) + """

                VideoContext:
                """ + json(context)
                + executeSuffix(modeInstruction);
    }

    public String critique(VideoContext context,
                           AgentState.AgentPlan plan,
                           AnalysisResult result,
                           String modeInstruction) {
        return """
                你是 Video Agent 的 Critic，只负责检查，不负责改写产物。
                检查标准：
                1. 是否覆盖用户目标和 Planner 的全部任务；
                2. conclusions 中的每条结论是否都有 evidence.claim 的明确绑定；
                3. 每条绑定证据的时间戳、来源和原文是否能在 VideoContext 中核验；
                4. 是否存在上下文不支持的结论；
                5. title、conclusions、evidence、suggestions 是否完整。

                只有全部满足时 passed 才能为 true。
                feedback 只填写能够基于当前 VideoContext 直接重写的修改动作。
                missingRequirements 填写未覆盖的用户目标或 Planner 任务。
                unsupportedClaims 填写当前 VideoContext 无法支持、需要重新检索证据的结论。
                requiredTimestamps 只填写需要定向加载原始证据的时间戳；无需补充证据时返回空数组。
                只返回 JSON：
                {
                  "passed": false,
                  "feedback": ["具体修改建议"],
                  "missingRequirements": ["遗漏要求"],
                  "unsupportedClaims": ["无证据结论"],
                  "requiredTimestamps": [120000]
                }

                Plan:
                """ + json(plan) + """

                Draft:
                """ + json(result) + """

                VideoContext:
                """ + json(context)
                + modeSuffix("本次审查模式的额外校验要求：", modeInstruction);
    }

    /**
     * 通用模式指令后缀。指令为空时返回空串,确保 GENERAL 模式的 prompt 与引入模式体系前逐字节一致;
     * 非空时以固定前缀追加到 prompt 末尾。
     */
    private String modeSuffix(String prefix, String modeInstruction) {
        return (modeInstruction == null || modeInstruction.isBlank())
                ? ""
                : "\n\n" + prefix + modeInstruction;
    }

    /**
     * Executor 专用后缀:除追加模式产物要求外,还告知模型在 JSON 中额外输出 sections 数组。
     * 指令为空时返回空串,GENERAL 产物结构不变。
     */
    private String executeSuffix(String modeInstruction) {
        if (modeInstruction == null || modeInstruction.isBlank()) return "";
        return "\n\n本次分析模式的额外产物要求：" + modeInstruction
                + "\n在返回的 JSON 中额外包含一个 \"sections\" 数组,每个元素形如 "
                + "{\"key\": \"英文标识\", \"title\": \"面向用户的标题\", \"items\": [\"要点\"]};"
                + "仍需保留 title、conclusions、evidence、suggestions,且这些额外段落也不得虚构、须基于视频内容。";
    }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("无法序列化模型输入", e);
        }
    }
}
