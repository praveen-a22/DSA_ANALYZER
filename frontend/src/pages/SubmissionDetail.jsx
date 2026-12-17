import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { submissionApi } from '../api/submissionApi';
import Editor from '@monaco-editor/react';
import Button from '../components/common/Button';
import Spinner from '../components/common/Spinner';
import Alert from '../components/common/Alert';
import AiAnalysisPanel from '../components/analysis/AiAnalysisPanel';
import {
  ArrowLeft,
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Clock,
  Cpu,
  Play,
  Copy,
  Check,
  Code2,
  Terminal,
  EyeOff,
  Flame,
  ExternalLink,
} from 'lucide-react';

export default function SubmissionDetail() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [submission, setSubmission] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [copiedCode, setCopiedCode] = useState(false);
  const [selectedCaseIndex, setSelectedCaseIndex] = useState(0);

  useEffect(() => {
    const fetchDetail = async () => {
      setLoading(true);
      setError('');
      try {
        const res = await submissionApi.getSubmissionById(id);
        if (res && res.success && res.data) {
          setSubmission(res.data);
        }
      } catch (err) {
        setError(err.response?.data?.message || err.message || 'Failed to load submission.');
      } finally {
        setLoading(false);
      }
    };

    fetchDetail();
  }, [id]);

  const handleCopyCode = () => {
    if (submission?.sourceCode) {
      navigator.clipboard.writeText(submission.sourceCode);
      setCopiedCode(true);
      setTimeout(() => setCopiedCode(false), 2000);
    }
  };

  const handleReopenInEditor = () => {
    if (submission) {
      navigate(`/problems/${submission.problemSlug}?loadSubmission=${submission.id}`);
    }
  };

  if (loading) {
    return (
      <div className="min-h-[70vh] flex items-center justify-center">
        <Spinner size="lg" label="Loading submission details..." />
      </div>
    );
  }

  if (error || !submission) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-12">
        <Alert variant="error" className="mb-4">
          {error || 'Submission not found'}
        </Alert>
        <Link to="/submissions">
          <Button variant="secondary" icon={ArrowLeft}>
            Back to Submissions
          </Button>
        </Link>
      </div>
    );
  }

  const {
    problemId,
    problemTitle,
    problemSlug,
    language,
    sourceCode,
    status,
    executionTimeMs,
    memoryUsedKb,
    passedTestCases,
    totalTestCases,
    compileOutput,
    createdAt,
    results = [],
  } = submission;

  const monacoLanguage = language === 'CPP' ? 'cpp' : language === 'JAVA' ? 'java' : 'python';
  const selectedCase = results[selectedCaseIndex] || results[0];

  const getVerdictBadge = () => {
    switch (status) {
      case 'ACCEPTED':
        return (
          <div className="flex items-center gap-2 text-emerald-400 bg-emerald-500/10 border border-emerald-500/30 px-3 py-1.5 rounded-lg font-bold text-sm">
            <CheckCircle2 className="w-5 h-5 text-emerald-400" />
            Accepted
          </div>
        );
      case 'WRONG_ANSWER':
        return (
          <div className="flex items-center gap-2 text-rose-400 bg-rose-500/10 border border-rose-500/30 px-3 py-1.5 rounded-lg font-bold text-sm">
            <XCircle className="w-5 h-5 text-rose-400" />
            Wrong Answer
          </div>
        );
      case 'COMPILATION_ERROR':
        return (
          <div className="flex items-center gap-2 text-amber-400 bg-amber-500/10 border border-amber-500/30 px-3 py-1.5 rounded-lg font-bold text-sm">
            <AlertTriangle className="w-5 h-5 text-amber-400" />
            Compilation Error
          </div>
        );
      case 'TIME_LIMIT_EXCEEDED':
        return (
          <div className="flex items-center gap-2 text-orange-400 bg-orange-500/10 border border-orange-500/30 px-3 py-1.5 rounded-lg font-bold text-sm">
            <Clock className="w-5 h-5 text-orange-400" />
            Time Limit Exceeded
          </div>
        );
      case 'MEMORY_LIMIT_EXCEEDED':
        return (
          <div className="flex items-center gap-2 text-purple-400 bg-purple-500/10 border border-purple-500/30 px-3 py-1.5 rounded-lg font-bold text-sm">
            <Cpu className="w-5 h-5 text-purple-400" />
            Memory Limit Exceeded
          </div>
        );
      case 'RUNTIME_ERROR':
        return (
          <div className="flex items-center gap-2 text-rose-400 bg-rose-500/10 border border-rose-500/30 px-3 py-1.5 rounded-lg font-bold text-sm">
            <Flame className="w-5 h-5 text-rose-400" />
            Runtime Error
          </div>
        );
      default:
        return (
          <div className="flex items-center gap-2 text-slate-300 bg-slate-800 border border-slate-700 px-3 py-1.5 rounded-lg font-bold text-sm">
            {status}
          </div>
        );
    }
  };

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      {/* Top Navigation */}
      <div className="flex items-center justify-between flex-wrap gap-4">
        <Link to="/submissions">
          <Button variant="ghost" size="sm" icon={ArrowLeft}>
            Back to Submissions
          </Button>
        </Link>

        {/* Re-open in Editor Button */}
        <Button
          variant="primary"
          size="sm"
          onClick={handleReopenInEditor}
          icon={Play}
          className="shadow-md shadow-indigo-600/30"
        >
          Re-open in Workspace
        </Button>
      </div>

      {/* Overview Banner */}
      <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 shadow-xl space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-800 pb-4">
          <div>
            <div className="flex items-center gap-2 text-xs text-slate-500">
              <span>Submission #{submission.id}</span>
              <span>•</span>
              <span>{new Date(createdAt).toLocaleString()}</span>
            </div>
            <h1 className="text-xl sm:text-2xl font-extrabold text-white mt-1 flex items-center gap-2">
              <Link
                to={`/problems/${problemSlug}`}
                className="hover:text-indigo-400 transition-colors inline-flex items-center gap-1.5"
              >
                <span>#{problemId}</span>
                <span>{problemTitle}</span>
                <ExternalLink className="w-4 h-4 text-slate-500" />
              </Link>
            </h1>
          </div>

          <div className="flex items-center gap-3">
            {getVerdictBadge()}
          </div>
        </div>

        {/* Performance Metrics */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 text-xs">
          <div className="p-3 rounded-lg bg-slate-950/70 border border-slate-800/80 space-y-1">
            <span className="text-[10px] uppercase tracking-wider text-slate-500 font-semibold">
              Test Cases Passed
            </span>
            <div className="text-base font-bold text-white font-mono">
              {passedTestCases} / {totalTestCases}
            </div>
          </div>

          <div className="p-3 rounded-lg bg-slate-950/70 border border-slate-800/80 space-y-1">
            <span className="text-[10px] uppercase tracking-wider text-slate-500 font-semibold">
              Execution Time
            </span>
            <div className="text-base font-bold text-white font-mono flex items-center gap-1">
              <Clock className="w-4 h-4 text-slate-400" />
              {executionTimeMs != null ? `${executionTimeMs} ms` : '—'}
            </div>
          </div>

          <div className="p-3 rounded-lg bg-slate-950/70 border border-slate-800/80 space-y-1">
            <span className="text-[10px] uppercase tracking-wider text-slate-500 font-semibold">
              Memory Used
            </span>
            <div className="text-base font-bold text-white font-mono flex items-center gap-1">
              <Cpu className="w-4 h-4 text-slate-400" />
              {memoryUsedKb != null ? `${Math.round(memoryUsedKb / 1024)} MB` : '—'}
            </div>
          </div>

          <div className="p-3 rounded-lg bg-slate-950/70 border border-slate-800/80 space-y-1">
            <span className="text-[10px] uppercase tracking-wider text-slate-500 font-semibold">
              Language
            </span>
            <div className="text-base font-bold text-white font-mono flex items-center gap-1">
              <Code2 className="w-4 h-4 text-slate-400" />
              {language}
            </div>
          </div>
        </div>
      </div>

      {/* Submitted Code Section */}
      <div className="rounded-2xl bg-slate-900 border border-slate-800 shadow-xl overflow-hidden">
        <div className="flex items-center justify-between px-5 py-3 bg-slate-950/80 border-b border-slate-800 text-xs">
          <div className="flex items-center gap-2 text-slate-300 font-semibold">
            <Code2 className="w-4 h-4 text-indigo-400" />
            <span>Submitted Source Code ({language})</span>
          </div>
          <button
            type="button"
            onClick={handleCopyCode}
            className="flex items-center gap-1 text-[11px] text-slate-400 hover:text-slate-200 transition-colors px-2 py-1 rounded bg-slate-900 border border-slate-700"
          >
            {copiedCode ? (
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

        <div className="h-[360px]">
          <Editor
            height="360px"
            language={monacoLanguage}
            theme="vs-dark"
            value={sourceCode}
            options={{
              readOnly: true,
              fontSize: 13,
              fontFamily: "'JetBrains Mono', 'Fira Code', Menlo, Monaco, Consolas, monospace",
              minimap: { enabled: false },
              scrollBeyondLastLine: false,
              automaticLayout: true,
              lineNumbers: 'on',
              padding: { top: 12, bottom: 12 },
            }}
          />
        </div>
      </div>

      {/* Compilation Output if error */}
      {status === 'COMPILATION_ERROR' && compileOutput && (
        <div className="p-5 rounded-2xl bg-slate-900 border border-amber-500/30 space-y-2">
          <div className="flex items-center gap-2 text-xs font-bold text-amber-400">
            <Terminal className="w-4 h-4" />
            Compilation Diagnostic Output
          </div>
          <pre className="p-4 rounded-xl bg-slate-950 border border-slate-800 text-xs font-mono text-amber-200/90 whitespace-pre-wrap overflow-x-auto">
            {compileOutput}
          </pre>
        </div>
      )}

      {/* Test Cases Results Section */}
      {status !== 'COMPILATION_ERROR' && results.length > 0 && (
        <div className="p-5 rounded-2xl bg-slate-900 border border-slate-800 space-y-4">
          <div className="flex items-center justify-between text-xs border-b border-slate-800 pb-3">
            <span className="font-bold text-white flex items-center gap-2">
              <Terminal className="w-4 h-4 text-indigo-400" />
              Test Case Execution Breakdown
            </span>
            <span className="text-slate-400">
              {results.filter((r) => r.passed).length} of {results.length} test cases passed
            </span>
          </div>

          {/* Test Case Tab Bar */}
          <div className="flex items-center gap-2 overflow-x-auto pb-1 scrollbar-thin">
            {results.map((tc, idx) => {
              const isSelected = idx === selectedCaseIndex;
              return (
                <button
                  key={tc.id || idx}
                  type="button"
                  onClick={() => setSelectedCaseIndex(idx)}
                  className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold whitespace-nowrap transition-all border ${
                    isSelected
                      ? 'bg-slate-800 text-white border-indigo-500 shadow-sm'
                      : 'bg-slate-950/60 text-slate-400 border-slate-800 hover:bg-slate-800/60 hover:text-slate-300'
                  }`}
                >
                  {tc.passed ? (
                    <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400" />
                  ) : (
                    <XCircle className="w-3.5 h-3.5 text-rose-400" />
                  )}
                  <span>Case {idx + 1}</span>
                  {tc.sample && (
                    <span className="text-[10px] text-indigo-400 px-1 py-0.2 bg-indigo-500/10 rounded">
                      Sample
                    </span>
                  )}
                  {tc.hidden && (
                    <span className="text-[10px] text-amber-400 px-1 py-0.2 bg-amber-500/10 rounded">
                      Hidden
                    </span>
                  )}
                </button>
              );
            })}
          </div>

          {/* Selected Test Case Details */}
          {selectedCase && (
            <div className="p-4 rounded-xl bg-slate-950/80 border border-slate-800 space-y-3">
              <div className="flex items-center justify-between text-xs border-b border-slate-800/80 pb-2">
                <span className="font-bold text-white">
                  Case #{selectedCaseIndex + 1} ({selectedCase.status})
                </span>
                <span className="text-slate-400 text-[11px]">
                  Time: {selectedCase.executionTimeMs ?? 0} ms • Memory: {selectedCase.memoryUsedKb ?? 0} KB
                </span>
              </div>

              {selectedCase.hidden && selectedCase.input === null ? (
                <div className="p-4 rounded-lg bg-amber-500/5 border border-amber-500/20 text-xs text-amber-300 flex items-center gap-2.5">
                  <EyeOff className="w-4 h-4 text-amber-400 shrink-0" />
                  <div>
                    <strong className="block font-semibold">Hidden Test Case</strong>
                    <span className="text-slate-400">
                      Input and expected output are masked to prevent hardcoding.
                    </span>
                  </div>
                </div>
              ) : (
                <div className="space-y-3 text-xs">
                  {selectedCase.input && (
                    <div className="space-y-1">
                      <span className="font-semibold text-slate-400 uppercase tracking-wider text-[10px]">
                        Input:
                      </span>
                      <pre className="p-2.5 rounded bg-slate-900 border border-slate-800 font-mono text-slate-200 overflow-x-auto whitespace-pre-wrap">
                        {selectedCase.input}
                      </pre>
                    </div>
                  )}

                  {selectedCase.expectedOutput && (
                    <div className="space-y-1">
                      <span className="font-semibold text-slate-400 uppercase tracking-wider text-[10px]">
                        Expected Output:
                      </span>
                      <pre className="p-2.5 rounded bg-slate-900 border border-slate-800 font-mono text-emerald-400 overflow-x-auto whitespace-pre-wrap">
                        {selectedCase.expectedOutput}
                      </pre>
                    </div>
                  )}

                  {selectedCase.actualOutput !== null && (
                    <div className="space-y-1">
                      <span className="font-semibold text-slate-400 uppercase tracking-wider text-[10px]">
                        Actual Output:
                      </span>
                      <pre
                        className={`p-2.5 rounded bg-slate-900 border font-mono overflow-x-auto whitespace-pre-wrap ${
                          selectedCase.passed
                            ? 'border-emerald-500/30 text-emerald-300'
                            : 'border-rose-500/30 text-rose-300'
                        }`}
                      >
                        {selectedCase.actualOutput || '<No output produced>'}
                      </pre>
                    </div>
                  )}
                </div>
              )}
            </div>
          )}
        </div>
      )}

      {/* Embedded AI Analysis Panel */}
      <AiAnalysisPanel
        submissionId={submission.id}
        verdict={submission.status}
        language={submission.language}
        initialAnalysis={submission.analysis}
      />
    </div>
  );
}
