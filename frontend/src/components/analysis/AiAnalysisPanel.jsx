import React, { useState, useEffect } from 'react';
import { analysisApi } from '../../api/analysisApi';
import Editor from '@monaco-editor/react';
import Button from '../common/Button';
import Alert from '../common/Alert';
import {
  Sparkles,
  BrainCircuit,
  Check,
  Copy,
  Lightbulb,
  Clock,
  Cpu,
  Code2,
  AlertTriangle,
  ChevronDown,
  ChevronUp,
  RefreshCw,
  BookOpen,
} from 'lucide-react';

export default function AiAnalysisPanel({ submissionId, verdict, language = 'CPP', initialAnalysis = null }) {
  const [analysis, setAnalysis] = useState(initialAnalysis);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState('explanation'); // 'explanation' | 'code' | 'approach' | 'complexity'
  const [copied, setCopied] = useState(false);
  const [openHintIndex, setOpenHintIndex] = useState(null);

  // Check if analysis already exists for this submission when submissionId changes
  useEffect(() => {
    if (initialAnalysis) {
      setAnalysis(initialAnalysis);
      return;
    }

    let isMounted = true;
    const fetchExistingAnalysis = async () => {
      if (!submissionId) return;
      setError('');
      try {
        const res = await analysisApi.getSubmissionAnalysis(submissionId);
        if (isMounted && res && res.success && res.data) {
          setAnalysis(res.data);
        }
      } catch (err) {
        // 404 is normal if not analyzed yet; keep analysis null
        if (isMounted) {
          setAnalysis(null);
        }
      }
    };

    fetchExistingAnalysis();
    return () => {
      isMounted = false;
    };
  }, [submissionId, initialAnalysis]);

  const handleTriggerAnalysis = async () => {
    if (!submissionId) return;
    setLoading(true);
    setError('');
    try {
      const response = await analysisApi.analyzeSubmission(submissionId);
      if (response && response.success && response.data) {
        setAnalysis(response.data);
      }
    } catch (err) {
      const msg =
        err.response?.data?.message ||
        err.message ||
        'Failed to generate AI analysis. Please try again.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  const copyCode = () => {
    if (analysis?.correctedCode) {
      navigator.clipboard.writeText(analysis.correctedCode);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

  const toggleHint = (idx) => {
    setOpenHintIndex((prev) => (prev === idx ? null : idx));
  };

  const isAccepted = verdict === 'ACCEPTED';
  const monacoLanguage = language === 'CPP' ? 'cpp' : language === 'JAVA' ? 'java' : 'python';

  // 1. Initial State: Button to trigger analysis
  if (!analysis && !loading && !error) {
    return (
      <div className="p-5 rounded-xl bg-gradient-to-r from-indigo-950/40 via-purple-950/30 to-slate-900 border border-indigo-500/30 shadow-lg flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="flex items-center gap-3 text-left">
          <div className="p-2.5 rounded-xl bg-indigo-500/10 border border-indigo-500/20 text-indigo-400">
            <Sparkles className="w-6 h-6 animate-pulse" />
          </div>
          <div>
            <h4 className="text-sm font-bold text-white flex items-center gap-1.5">
              <span>AI Code Diagnosis & Feedback</span>
              <span className="text-[10px] px-2 py-0.5 rounded-full bg-indigo-500/20 text-indigo-300 font-normal">
                OpenRouter
              </span>
            </h4>
            <p className="text-xs text-slate-400 mt-0.5">
              {isAccepted
                ? 'Get automated algorithmic analysis, time/space complexity proof, and clean code optimization tips.'
                : 'Diagnose why your code failed, understand the root bug with plain-English explanation, and view corrected code.'}
            </p>
          </div>
        </div>

        <Button
          variant="primary"
          onClick={handleTriggerAnalysis}
          icon={Sparkles}
          className="shrink-0 bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-500 hover:to-purple-500 shadow-md shadow-indigo-500/20"
        >
          {isAccepted ? 'Analyze & Optimize with AI' : 'Diagnose with AI'}
        </Button>
      </div>
    );
  }

  // 2. Loading State: Skeleton
  if (loading) {
    return (
      <div className="p-6 rounded-xl bg-slate-900 border border-slate-800 shadow-xl space-y-4 animate-pulse">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <BrainCircuit className="w-5 h-5 text-indigo-400 animate-spin" />
            <span className="text-sm font-bold text-white">Synthesizing AI Diagnosis...</span>
          </div>
          <span className="text-xs text-slate-500">Communicating with OpenRouter model...</span>
        </div>

        <div className="space-y-2.5 pt-2">
          <div className="h-4 bg-slate-800 rounded w-3/4" />
          <div className="h-4 bg-slate-800 rounded w-1/2" />
          <div className="h-24 bg-slate-950 rounded border border-slate-800/80" />
        </div>
      </div>
    );
  }

  // 3. Error State with Retry
  if (error && !analysis) {
    return (
      <div className="p-5 rounded-xl bg-rose-950/40 border border-rose-500/30 text-rose-200 text-xs space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2 font-bold text-rose-400 text-sm">
            <AlertTriangle className="w-4 h-4" />
            AI Analysis Failed
          </div>
          <Button variant="ghost" size="sm" onClick={handleTriggerAnalysis} icon={RefreshCw}>
            Retry
          </Button>
        </div>
        <p>{error}</p>
      </div>
    );
  }

  // 4. Completed Analysis Result
  return (
    <div className="bg-slate-900 rounded-xl border border-indigo-500/30 overflow-hidden shadow-2xl space-y-4">
      {/* Header Bar */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 px-5 py-3.5 bg-gradient-to-r from-indigo-950/60 to-slate-950 border-b border-slate-800">
        <div className="flex items-center gap-2.5">
          <Sparkles className="w-5 h-5 text-indigo-400" />
          <div>
            <h4 className="text-sm font-bold text-white flex items-center gap-2">
              AI Algorithmic Diagnosis
              <span className="text-[10px] font-mono px-2 py-0.5 rounded bg-indigo-500/15 text-indigo-300 border border-indigo-500/30">
                {analysis.modelUsed || 'OpenRouter'}
              </span>
            </h4>
          </div>
        </div>

        {/* Tab Controls */}
        <div className="flex items-center gap-1 bg-slate-900/90 p-1 rounded-lg border border-slate-800 text-xs">
          <button
            type="button"
            onClick={() => setActiveTab('explanation')}
            className={`px-3 py-1 rounded-md font-semibold transition-colors flex items-center gap-1.5 ${
              activeTab === 'explanation'
                ? 'bg-indigo-600 text-white shadow'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <BookOpen className="w-3.5 h-3.5" />
            Explanation
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('code')}
            className={`px-3 py-1 rounded-md font-semibold transition-colors flex items-center gap-1.5 ${
              activeTab === 'code'
                ? 'bg-indigo-600 text-white shadow'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <Code2 className="w-3.5 h-3.5" />
            Corrected Code
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('approach')}
            className={`px-3 py-1 rounded-md font-semibold transition-colors flex items-center gap-1.5 ${
              activeTab === 'approach'
                ? 'bg-indigo-600 text-white shadow'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <BrainCircuit className="w-3.5 h-3.5" />
            Optimized Approach
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('complexity')}
            className={`px-3 py-1 rounded-md font-semibold transition-colors flex items-center gap-1.5 ${
              activeTab === 'complexity'
                ? 'bg-indigo-600 text-white shadow'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <Clock className="w-3.5 h-3.5" />
            Complexity
          </button>
        </div>
      </div>

      <div className="p-5 space-y-4">
        {/* TAB 1: EXPLANATION */}
        {activeTab === 'explanation' && (
          <div className="space-y-4 text-xs">
            {/* Mistake Summary Callout */}
            {analysis.mistakeSummary && (
              <div className="p-3.5 rounded-lg bg-indigo-500/10 border border-indigo-500/20 text-indigo-200">
                <span className="font-bold text-indigo-300 block mb-1 uppercase tracking-wider text-[10px]">
                  Summary of Finding:
                </span>
                <p className="text-xs leading-relaxed">{analysis.mistakeSummary}</p>
              </div>
            )}

            {/* Plain-Language Explanation */}
            <div className="space-y-1.5">
              <span className="font-bold text-slate-300 text-xs">
                Detailed Explanation:
              </span>
              <p className="text-slate-300 leading-relaxed text-xs whitespace-pre-line bg-slate-950/60 p-4 rounded-lg border border-slate-800">
                {analysis.explanation}
              </p>
            </div>

            {/* Failing Reason tied to test case */}
            {analysis.failingReason && (
              <div className="space-y-1.5">
                <span className="font-bold text-slate-300 text-xs">
                  Why It Failed on Test Cases:
                </span>
                <p className="text-slate-300 leading-relaxed text-xs whitespace-pre-line bg-slate-950/60 p-4 rounded-lg border border-slate-800">
                  {analysis.failingReason}
                </p>
              </div>
            )}

            {/* Progressive Hints Accordion */}
            {analysis.hints && analysis.hints.length > 0 && (
              <div className="space-y-2 pt-2 border-t border-slate-800">
                <span className="font-bold text-slate-400 uppercase tracking-wider text-[10px] flex items-center gap-1.5">
                  <Lightbulb className="w-3.5 h-3.5 text-amber-400" />
                  Progressive Hints (Reveal Step-by-Step):
                </span>
                <div className="space-y-2">
                  {analysis.hints.map((hint, idx) => {
                    const isOpen = openHintIndex === idx;
                    return (
                      <div
                        key={idx}
                        className="rounded-lg bg-slate-950/80 border border-slate-800 overflow-hidden"
                      >
                        <button
                          type="button"
                          onClick={() => toggleHint(idx)}
                          className="w-full flex items-center justify-between px-3.5 py-2.5 text-left text-xs text-slate-300 hover:bg-slate-900 transition-colors"
                        >
                          <span className="font-semibold text-slate-300">
                            Hint #{idx + 1}
                          </span>
                          {isOpen ? (
                            <ChevronUp className="w-3.5 h-3.5 text-slate-400" />
                          ) : (
                            <ChevronDown className="w-3.5 h-3.5 text-slate-400" />
                          )}
                        </button>
                        {isOpen && (
                          <div className="px-3.5 py-2.5 border-t border-slate-800 text-xs text-amber-200/90 bg-amber-500/5">
                            {hint}
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              </div>
            )}
          </div>
        )}

        {/* TAB 2: CORRECTED CODE */}
        {activeTab === 'code' && (
          <div className="space-y-3">
            <div className="flex items-center justify-between text-xs text-slate-400">
              <span>Corrected & Working Solution:</span>
              <button
                type="button"
                onClick={copyCode}
                className="flex items-center gap-1 text-[11px] text-slate-400 hover:text-slate-200 transition-colors px-2 py-1 rounded bg-slate-800 border border-slate-700"
              >
                {copied ? (
                  <>
                    <Check className="w-3.5 h-3.5 text-emerald-400" />
                    <span className="text-emerald-400">Copied</span>
                  </>
                ) : (
                  <>
                    <Copy className="w-3.5 h-3.5" />
                    <span>Copy Code</span>
                  </>
                )}
              </button>
            </div>

            <div className="rounded-lg overflow-hidden border border-slate-800 bg-slate-950">
              <Editor
                height="320px"
                language={monacoLanguage}
                theme="vs-dark"
                value={analysis.correctedCode || '// No corrected code provided'}
                options={{
                  readOnly: true,
                  fontSize: 13,
                  fontFamily: "'JetBrains Mono', 'Fira Code', Menlo, Monaco, Consolas, monospace",
                  minimap: { enabled: false },
                  scrollBeyondLastLine: false,
                  automaticLayout: true,
                  lineNumbers: 'on',
                  padding: { top: 10, bottom: 10 },
                }}
              />
            </div>
          </div>
        )}

        {/* TAB 3: OPTIMIZED APPROACH */}
        {activeTab === 'approach' && (
          <div className="space-y-3 text-xs">
            <span className="font-bold text-slate-300 text-xs block">
              Optimal Algorithmic Strategy:
            </span>
            <div className="p-4 rounded-lg bg-slate-950/80 border border-slate-800 text-slate-200 text-xs leading-relaxed whitespace-pre-line">
              {analysis.optimizedApproach || 'Standard direct simulation.'}
            </div>
          </div>
        )}

        {/* TAB 4: COMPLEXITY */}
        {activeTab === 'complexity' && (
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-1">
            <div className="p-4 rounded-xl bg-slate-950/80 border border-slate-800 space-y-2">
              <div className="flex items-center gap-2 text-indigo-400">
                <Clock className="w-4 h-4" />
                <span className="font-bold text-xs uppercase tracking-wider">
                  Time Complexity
                </span>
              </div>
              <div className="text-xl font-mono font-extrabold text-white">
                {analysis.timeComplexity || 'O(n)'}
              </div>
              <p className="text-[11px] text-slate-400">
                Evaluates algorithmic operational growth relative to input data size constraints.
              </p>
            </div>

            <div className="p-4 rounded-xl bg-slate-950/80 border border-slate-800 space-y-2">
              <div className="flex items-center gap-2 text-purple-400">
                <Cpu className="w-4 h-4" />
                <span className="font-bold text-xs uppercase tracking-wider">
                  Space Complexity
                </span>
              </div>
              <div className="text-xl font-mono font-extrabold text-white">
                {analysis.spaceComplexity || 'O(1)'}
              </div>
              <p className="text-[11px] text-slate-400">
                Quantifies auxiliary heap, stack, or auxiliary data structure storage overhead.
              </p>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
