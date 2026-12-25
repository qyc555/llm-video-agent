package com.example.server.infrastructure.llm;

import com.example.server.domain.agent.AgentState;
import com.example.server.domain.agent.AnalysisResult;
import com.example.server.domain.analysis.ModeClassification;
import com.example.server.domain.context.VideoChunk;
import com.example.server.domain.context.VideoContext;
import com.example.server.domain.context.VideoRetrievalIntent;
import dev.langchain4j.agent.tool.ToolSpecification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

/**
 * 基于 OpenAI 兼容协议（默认 DeepSeek）的 {@link AgentModel} 实现。
 *
 * <p>只负责把业务角色映射到 {@link AgentPrompts} 的提示词，并委托 {@link ChatGateway} 完成调用；
 * 角色级异常统一包装为 {@link IllegalStateException}，保持与旧实现一致的错误语义。
 */
@Component
public class DeepSeekAgentModel implements AgentModel {

    private final ChatGateway gateway;
    private final AgentPrompts prompts;

    public DeepSeekAgentModel(ChatGateway gateway, AgentPrompts prompts) {
        this.gateway = gateway;
        this.prompts = prompts;
    }

    @Override
    public AgentState.AgentPlan plan(VideoContext context, String modeInstruction) {
        try {
            return gateway.structuredChat("PLANNER",
                    prompts.plan(context, modeInstruction), AgentState.AgentPlan.class);
        } catch (Exception e) {
            throw new IllegalStateException("Agent 任务规划失败", e);
        }
    }

    @Override
    public AgentState.AgentPlan replan(VideoContext context,
                                       AgentState.AgentPlan currentPlan,
                                       AgentState.CriticResult critique,
                                       String modeInstruction) {
        try {
            return gateway.structuredChat("REPLANNER",
                    prompts.replan(context, currentPlan, critique, modeInstruction),
                    AgentState.AgentPlan.class);
        } catch (Exception e) {
            throw new IllegalStateException("Agent 任务重规划失败", e);
        }
    }

    @Override
    public AgentState.AgentPlan repairPlan(VideoContext context,
                                           AgentState.AgentPlan invalidPlan,
                                           String modeInstruction) {
        try {
            return gateway.structuredChat("PLANNER_REPAIR",
                    prompts.repairPlan(context, invalidPlan, modeInstruction),
                    AgentState.AgentPlan.class);
        } catch (Exception e) {
            throw new IllegalStateException("Agent 任务计划修复失败", e);
        }
    }

    @Override
    public VideoRetrievalIntent planRetrieval(String goal) {
        try {
            return gateway.structuredChat("RETRIEVAL_PLANNER",
                    prompts.planRetrieval(goal), VideoRetrievalIntent.class);
        } catch (Exception e) {
            throw new IllegalStateException("视频检索目标拆解失败", e);
        }
    }

    @Override
    public ModeClassification classifyMode(String goal) {
        try {
            return gateway.structuredChat("MODE_ROUTER",
                    prompts.classifyMode(goal), ModeClassification.class);
        } catch (Exception e) {
            throw new IllegalStateException("意图路由分类失败", e);
        }
    }

    @Override
    public VideoChunk.ChunkSummary summarizeChunk(List<VideoContext.VideoSegment> segments) {
        try {
            return gateway.structuredChat("CHUNK_SUMMARY",
                    prompts.summarizeChunk(segments), VideoChunk.ChunkSummary.class);
        } catch (Exception e) {
            throw new IllegalStateException("视频片段摘要失败", e);
        }
    }

    @Override
    public AnalysisResult execute(VideoContext context,
                                  AgentState.AgentPlan plan,
                                  AgentState.CriticResult previousCritique,
                                  String modeInstruction) {
        try {
            return gateway.structuredChat("EXECUTOR",
                    prompts.execute(context, plan, previousCritique, modeInstruction),
                    AnalysisResult.class);
        } catch (Exception e) {
            throw new IllegalStateException("Agent 执行失败", e);
        }
    }

    @Override
    public AgentState.CriticResult critique(VideoContext context,
                                            AgentState.AgentPlan plan,
                                            AnalysisResult result,
                                            String modeInstruction) {
        try {
            return gateway.structuredChat("CRITIC",
                    prompts.critique(context, plan, result, modeInstruction),
                    AgentState.CriticResult.class);
        } catch (Exception e) {
            throw new IllegalStateException("Critic 校验失败", e);
        }
    }

    @Override
    public String chatWithTools(String stage,
                                String systemPrompt,
                                String userPrompt,
                                List<ToolSpecification> toolSpecifications,
                                Function<String, String> toolExecutor,
                                int maxRounds) {
        return gateway.chatWithTools(stage, systemPrompt, userPrompt,
                toolSpecifications, toolExecutor, maxRounds);
    }
}
