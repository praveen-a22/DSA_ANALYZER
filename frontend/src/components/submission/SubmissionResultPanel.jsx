import React, { useState } from 'react';
import {
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Clock,
  Cpu,
  Terminal,
  Copy,
  Check,
  EyeOff,
  Flame,
} from 'lucide-react';

export default function SubmissionResultPanel({ submission, loading = false, error = '' }) {
  const [selectedCaseIndex, setSelectedCaseIndex] = useState(0);
  const [copied, setCopied] = useState(false);

  if (loading) {
    return (
      <div className="bg-slate-900 rounded-xl border border-slate-800 p-8 text-center space-y-3 shadow-lg">
        <div className="inline-block animate-spin rounded-full h-8 w-8 border-4 border-indigo-500 border-t-transparent" />
        <h4 className="text-sm font-bold text-white">Running Sandbox Execution...</h4>
        <p className="text-xs text-slate-400">
          Compiling code and evaluating against test cases in parallel...
        </p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-rose-950/40 border border-rose-500/30 rounded-xl p-5 text-rose-200 text-xs space-y-2">
        <div className="flex items-center gap-2 font-bold text-rose-400 text-sm">
          <AlertTriangle className="w-4 h-4" />
          Execution Error
        </div>
        <p>{error}</p>
      </div>
    );
  }

  if (!submission) {
    return (
      <div className="bg-slate-900/60 rounded-xl border border-dashed border-slate-800 p-8 text-center text-slate-500 text-xs">
        Submit your code above to view the sandbox execution verdict, runtime metrics, and test case details.
      </div>
    );
  }

  const {
    status,
    passedTestCases,
    totalTestCases,
    executionTimeMs,
    memoryUsedKb,
    compileOutput,
    results = [],
  } = submission;

  const isAccepted = status === 'ACCEPTED';
  const isCompileError = status === 'COMPILATION_ERROR';

  const copyCompileError = () => {
    if (compileOutput) {
      navigator.clipboard.writeText(compileOutput);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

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
    <div className="bg-slate-900 rounded-xl border border-slate-800 overflow-hidden shadow-xl space-y-4 p-5">
      {/* Top Verdict Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-800 pb-4">
        <div className="flex items-center gap-3">
          {getVerdictBadge()}
          <span className="text-xs text-slate-400">
            Passed <strong className="text-white">{passedTestCases}</strong> of{' '}
            <strong className="text-white">{totalTestCases}</strong> test cases
          </span>
        </div>

        {/* Runtime & Memory Stats */}
        {!isCompileError && (
          <div className="flex items-center gap-4 text-xs">
            <div className="flex items-center gap-1.5 text-slate-300 bg-slate-950/60 px-2.5 py-1 rounded border border-slate-800">
              <Clock className="w-3.5 h-3.5 text-indigo-400" />
              <span>
                Runtime: <strong className="text-white">{executionTimeMs ?? 0} ms</strong>
              </span>
            </div>
            <div className="flex items-center gap-1.5 text-slate-300 bg-slate-950/60 px-2.5 py-1 rounded border border-slate-800">
              <Cpu className="w-3.5 h-3.5 text-indigo-400" />
              <span>
                Memory:{' '}
                <strong className="text-white">
                  {memoryUsedKb ? Math.round(memoryUsedKb / 1024) : 0} MB
                </strong>
              </span>
            </div>
          </div>
        )}
      </div>

      {/* Compilation Error View */}
      {isCompileError && compileOutput && (
        <div className="space-y-2">
          <div className="flex items-center justify-between text-xs text-amber-400 font-semibold">
            <span className="flex items-center gap-1.5">
              <Terminal className="w-4 h-4" />
              Compiler Diagnostics
            </span>
            <button
              type="button"
              onClick={copyCompileError}
              className="inline-flex items-center gap-1 text-[11px] text-slate-400 hover:text-slate-200"
            >
              {copied ? (
                <>
                  <Check className="w-3.5 h-3.5 text-emerald-400" />
                  <span className="text-emerald-400">Copied</span>
                </>
              ) : (
                <>
                  <Copy className="w-3.5 h-3.5" />
                  <span>Copy Log</span>
                </>
              )}
            </button>
          </div>
          <pre className="p-3.5 rounded-lg bg-slate-950 border border-amber-500/20 text-xs font-mono text-amber-200/90 overflow-x-auto whitespace-pre-wrap leading-relaxed">
            {compileOutput}
          </pre>
        </div>
      )}

      {/* Test Cases Tab Bar & Detail */}
      {!isCompileError && results.length > 0 && (
        <div className="space-y-4 pt-1">
          {/* Tabs for each test case */}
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
                <div className="flex items-center gap-2">
                  <span className="font-bold text-white">
                    Test Case #{selectedCaseIndex + 1}
                  </span>
                  <span
                    className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                      selectedCase.passed
                        ? 'bg-emerald-500/15 text-emerald-400 border border-emerald-500/30'
                        : 'bg-rose-500/15 text-rose-400 border border-rose-500/30'
                    }`}
                  >
                    {selectedCase.status}
                  </span>
                </div>
                <div className="flex items-center gap-3 text-slate-400 text-[11px]">
                  <span>Time: {selectedCase.executionTimeMs ?? 0} ms</span>
                  <span>Memory: {selectedCase.memoryUsedKb ?? 0} KB</span>
                </div>
              </div>

              {/* If Hidden and Masked */}
              {selectedCase.hidden && selectedCase.input === null ? (
                <div className="p-4 rounded-lg bg-amber-500/5 border border-amber-500/20 text-xs text-amber-300 flex items-center gap-2.5">
                  <EyeOff className="w-4 h-4 text-amber-400 shrink-0" />
                  <div>
                    <strong className="block font-semibold">Hidden Test Case</strong>
                    <span className="text-slate-400">
                      Input and expected output are hidden to ensure robust algorithmic generalization.
                    </span>
                  </div>
                </div>
              ) : (
                /* Visible / Sample Case Details */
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
                        Your Output:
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

                  {selectedCase.stderr && (
                    <div className="space-y-1">
                      <span className="font-semibold text-rose-400 uppercase tracking-wider text-[10px]">
                        Standard Error / Crash Trace:
                      </span>
                      <pre className="p-2.5 rounded bg-slate-900 border border-rose-500/30 font-mono text-rose-300 overflow-x-auto whitespace-pre-wrap">
                        {selectedCase.stderr}
                      </pre>
                    </div>
                  )}
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
