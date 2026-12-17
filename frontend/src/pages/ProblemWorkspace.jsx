import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate, useSearchParams } from 'react-router-dom';
import { problemApi } from '../api/problemApi';
import { submissionApi } from '../api/submissionApi';
import { useAuth } from '../context/AuthContext';
import DifficultyBadge from '../components/problem/DifficultyBadge';
import CodeEditor from '../components/editor/CodeEditor';
import SubmissionResultPanel from '../components/submission/SubmissionResultPanel';
import AiAnalysisPanel from '../components/analysis/AiAnalysisPanel';
import Button from '../components/common/Button';
import Spinner from '../components/common/Spinner';
import Alert from '../components/common/Alert';
import { getStarterCode } from '../utils/starterCode';
import {
  ArrowLeft,
  Clock,
  Cpu,
  FileText,
  History,
  Copy,
  Check,
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Sparkles,
  Code2,
  ExternalLink,
} from 'lucide-react';

export default function ProblemWorkspace() {
  const { idOrSlug } = useParams();
  const [searchParams] = useSearchParams();
  const loadSubmissionId = searchParams.get('loadSubmission');
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();

  // Problem State
  const [problem, setProblem] = useState(null);
  const [problemLoading, setProblemLoading] = useState(true);
  const [problemError, setProblemError] = useState('');

  // Active Tab in Left Pane: 'description' | 'submissions'
  const [activeLeftTab, setActiveLeftTab] = useState('description');

  // Editor State
  const [language, setLanguage] = useState('CPP');
  const [code, setCode] = useState('');
  const [copiedIndex, setCopiedIndex] = useState(null);

  // Execution & Submission State
  const [evaluating, setEvaluating] = useState(false);
  const [latestSubmission, setLatestSubmission] = useState(null);
  const [submitError, setSubmitError] = useState('');

  // Submission History State
  const [history, setHistory] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(false);

  // Fetch Problem Details & optionally prefill submission from query param
  useEffect(() => {
    const fetchProblem = async () => {
      setProblemLoading(true);
      setProblemError('');
      try {
        const response = await problemApi.getProblem(idOrSlug);
        if (response && response.success && response.data) {
          const prob = response.data;
          setProblem(prob);

          if (loadSubmissionId) {
            try {
              const subRes = await submissionApi.getSubmissionById(loadSubmissionId);
              if (subRes && subRes.success && subRes.data) {
                setCode(subRes.data.sourceCode);
                if (subRes.data.language) setLanguage(subRes.data.language);
                setLatestSubmission(subRes.data);
                return;
              }
            } catch (err) {
              console.warn('Could not load submission code from query param', err);
            }
          }
          setCode(getStarterCode(language, prob.title));
        }
      } catch (err) {
        setProblemError(err.response?.data?.message || err.message || 'Problem not found');
      } finally {
        setProblemLoading(false);
      }
    };

    fetchProblem();
  }, [idOrSlug, loadSubmissionId]);

  // Fetch Submissions History for current user and problem
  const fetchSubmissionsHistory = async () => {
    if (!isAuthenticated || !problem) return;
    setHistoryLoading(true);
    try {
      const response = await submissionApi.getSubmissions({
        problemId: problem.id,
        page: 0,
        size: 50,
      });
      if (response && response.success && response.data) {
        setHistory(response.data.content || []);
      }
    } catch (err) {
      console.error('Failed to load submission history', err);
    } finally {
      setHistoryLoading(false);
    }
  };

  useEffect(() => {
    if (activeLeftTab === 'submissions' && isAuthenticated && problem) {
      fetchSubmissionsHistory();
    }
  }, [activeLeftTab, isAuthenticated, problem]);

  const handleLoadCode = async (subId, e) => {
    e?.stopPropagation();
    try {
      const res = await submissionApi.getSubmissionById(subId);
      if (res && res.success && res.data) {
        if (
          window.confirm(
            'Load code from this submission into the editor? Any unsaved edits will be replaced.'
          )
        ) {
          setCode(res.data.sourceCode);
          if (res.data.language) setLanguage(res.data.language);
          setLatestSubmission(res.data);
        }
      }
    } catch (err) {
      console.error('Failed to load submission code', err);
    }
  };

  const handleResetCode = () => {
    if (window.confirm('Reset code to starter template? Your unsaved changes will be lost.')) {
      setCode(getStarterCode(language, problem?.title || ''));
    }
  };

  const handleLanguageChange = (newLang) => {
    setLanguage(newLang);
    setCode(getStarterCode(newLang, problem?.title || ''));
  };

  const copyToClipboard = (text, index) => {
    navigator.clipboard.writeText(text);
    setCopiedIndex(index);
    setTimeout(() => setCopiedIndex(null), 2000);
  };

  // Submit Code to Sandbox Execution
  const handleSubmit = async () => {
    if (!isAuthenticated) {
      navigate('/login', { state: { from: `/problems/${idOrSlug}` } });
      return;
    }

    if (!code || !code.trim()) {
      setSubmitError('Source code cannot be empty.');
      return;
    }

    setEvaluating(true);
    setSubmitError('');

    try {
      const payload = {
        problemId: problem.id,
        language: language,
        sourceCode: code,
      };

      const response = await submissionApi.createSubmission(payload);
      if (response && response.success && response.data) {
        setLatestSubmission(response.data);
      }
    } catch (err) {
      const msg =
        err.response?.data?.message ||
        err.message ||
        'Execution request failed. Please try again.';
      setSubmitError(msg);
    } finally {
      setEvaluating(false);
    }
  };

  const handleSelectHistorySubmission = async (subId) => {
    try {
      const response = await submissionApi.getSubmissionById(subId);
      if (response && response.success && response.data) {
        setLatestSubmission(response.data);
      }
    } catch (err) {
      console.error('Failed to load historical submission details', err);
    }
  };

  if (problemLoading) {
    return (
      <div className="min-h-[70vh] flex items-center justify-center">
        <Spinner size="lg" label="Loading problem workspace..." />
      </div>
    );
  }

  if (problemError || !problem) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-12">
        <Alert variant="error" className="mb-4">
          {problemError || 'Problem not found'}
        </Alert>
        <Link to="/problems">
          <Button variant="secondary" icon={ArrowLeft}>
            Back to Problem Catalog
          </Button>
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-[1700px] mx-auto px-3 sm:px-6 py-4 space-y-4">
      {/* Top Bar Navigation */}
      <div className="flex items-center justify-between border-b border-slate-800 pb-3">
        <div className="flex items-center gap-3">
          <Link to="/problems">
            <Button variant="ghost" size="sm" icon={ArrowLeft}>
              Problems
            </Button>
          </Link>
          <div className="h-4 w-px bg-slate-800" />
          <h1 className="text-lg font-bold text-white flex items-center gap-2">
            <span>#{problem.id}</span>
            <span>{problem.title}</span>
          </h1>
          <DifficultyBadge difficulty={problem.difficulty} size="sm" />
        </div>

        <div className="flex items-center gap-4 text-xs text-slate-400">
          <span className="flex items-center gap-1">
            <Clock className="w-3.5 h-3.5 text-slate-500" />
            {problem.timeLimitMs} ms
          </span>
          <span className="flex items-center gap-1">
            <Cpu className="w-3.5 h-3.5 text-slate-500" />
            {Math.round(problem.memoryLimitKb / 1024)} MB
          </span>
        </div>
      </div>

      {/* Main 2-Column Split Workspace */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
        {/* Left Column: Problem Statement & History Tabs (5 cols) */}
        <div className="lg:col-span-5 flex flex-col h-[calc(100vh-140px)] min-h-[600px] bg-slate-900 rounded-xl border border-slate-800 overflow-hidden shadow-xl">
          {/* Tab Header */}
          <div className="flex items-center border-b border-slate-800 bg-slate-950/70 px-3 pt-2">
            <button
              type="button"
              onClick={() => setActiveLeftTab('description')}
              className={`flex items-center gap-2 px-4 py-2 text-xs font-semibold rounded-t-lg transition-colors border-b-2 ${
                activeLeftTab === 'description'
                  ? 'border-indigo-500 text-white bg-slate-900'
                  : 'border-transparent text-slate-400 hover:text-slate-200'
              }`}
            >
              <FileText className="w-3.5 h-3.5" />
              Description
            </button>
            <button
              type="button"
              onClick={() => setActiveLeftTab('submissions')}
              className={`flex items-center gap-2 px-4 py-2 text-xs font-semibold rounded-t-lg transition-colors border-b-2 ${
                activeLeftTab === 'submissions'
                  ? 'border-indigo-500 text-white bg-slate-900'
                  : 'border-transparent text-slate-400 hover:text-slate-200'
              }`}
            >
              <History className="w-3.5 h-3.5" />
              Submissions
            </button>
          </div>

          {/* Left Tab Content */}
          <div className="flex-1 overflow-y-auto p-5 space-y-5 text-slate-300 text-sm scrollbar-thin">
            {activeLeftTab === 'description' ? (
              <>
                {/* Problem Description */}
                <div className="prose prose-invert max-w-none text-slate-200 text-sm leading-relaxed whitespace-pre-line space-y-4">
                  {problem.description}
                </div>

                {/* Constraints */}
                {problem.constraints && (
                  <div className="space-y-2 pt-4 border-t border-slate-800">
                    <h4 className="text-xs font-bold uppercase tracking-wider text-slate-400">
                      Constraints
                    </h4>
                    <div className="p-3.5 rounded-lg bg-slate-950/80 border border-slate-800 text-xs font-mono text-slate-300 whitespace-pre-line">
                      {problem.constraints}
                    </div>
                  </div>
                )}

                {/* Sample Test Cases */}
                <div className="space-y-4 pt-4 border-t border-slate-800">
                  <h4 className="text-xs font-bold uppercase tracking-wider text-slate-400">
                    Sample Examples
                  </h4>
                  {problem.testCases
                    ?.filter((tc) => tc.sample)
                    .map((tc, idx) => (
                      <div
                        key={tc.id || idx}
                        className="p-3.5 rounded-xl bg-slate-950/90 border border-slate-800 space-y-2 text-xs"
                      >
                        <div className="flex items-center justify-between">
                          <span className="font-bold text-slate-300">
                            Example {idx + 1}
                          </span>
                          <button
                            type="button"
                            onClick={() => copyToClipboard(tc.input, idx)}
                            className="flex items-center gap-1 text-[11px] text-slate-400 hover:text-slate-200"
                          >
                            {copiedIndex === idx ? (
                              <>
                                <Check className="w-3 h-3 text-emerald-400" />
                                <span className="text-emerald-400">Copied</span>
                              </>
                            ) : (
                              <>
                                <Copy className="w-3 h-3" />
                                <span>Copy</span>
                              </>
                            )}
                          </button>
                        </div>
                        <div>
                          <span className="text-[10px] text-slate-500 uppercase tracking-wider block font-semibold">
                            Input:
                          </span>
                          <pre className="p-2 rounded bg-slate-900 border border-slate-800/80 font-mono text-slate-200 overflow-x-auto whitespace-pre-wrap">
                            {tc.input}
                          </pre>
                        </div>
                        <div>
                          <span className="text-[10px] text-slate-500 uppercase tracking-wider block font-semibold">
                            Output:
                          </span>
                          <pre className="p-2 rounded bg-slate-900 border border-slate-800/80 font-mono text-emerald-400 overflow-x-auto whitespace-pre-wrap">
                            {tc.expectedOutput}
                          </pre>
                        </div>
                      </div>
                    ))}
                </div>
              </>
            ) : (
              /* Submissions History Tab */
              <div className="space-y-3">
                <div className="flex items-center justify-between text-xs text-slate-400 border-b border-slate-800 pb-2">
                  <span className="font-bold text-white">Your Past Submissions</span>
                  <button
                    type="button"
                    onClick={fetchSubmissionsHistory}
                    className="text-indigo-400 hover:text-indigo-300 text-xs"
                  >
                    Refresh
                  </button>
                </div>

                {historyLoading ? (
                  <div className="py-12 flex justify-center">
                    <Spinner size="md" label="Loading history..." />
                  </div>
                ) : history.length === 0 ? (
                  <div className="text-center py-12 text-slate-500 text-xs">
                    No submissions recorded yet for this problem.
                  </div>
                ) : (
                  <div className="space-y-2">
                    {history.map((sub) => {
                      const isAcc = sub.status === 'ACCEPTED';
                      return (
                        <div
                          key={sub.id}
                          onClick={() => handleSelectHistorySubmission(sub.id)}
                          className="p-3 rounded-lg bg-slate-950/80 border border-slate-800 hover:border-indigo-500/50 cursor-pointer transition-all flex flex-col gap-2 text-xs"
                        >
                          <div className="flex items-center justify-between">
                            <div className="flex items-center gap-2">
                              {isAcc ? (
                                <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0" />
                              ) : sub.status === 'COMPILATION_ERROR' ? (
                                <AlertTriangle className="w-4 h-4 text-amber-400 shrink-0" />
                              ) : (
                                <XCircle className="w-4 h-4 text-rose-400 shrink-0" />
                              )}
                              <div>
                                <span
                                  className={`font-bold block ${
                                    isAcc
                                      ? 'text-emerald-400'
                                      : sub.status === 'COMPILATION_ERROR'
                                      ? 'text-amber-400'
                                      : 'text-rose-400'
                                  }`}
                                >
                                  {sub.status}
                                </span>
                                <span className="text-[11px] text-slate-500">
                                  {new Date(sub.createdAt).toLocaleString()}
                                </span>
                              </div>
                            </div>

                            <div className="text-right text-[11px] text-slate-400">
                              <span>{sub.passedTestCases}/{sub.totalTestCases} Passed</span>
                              <span className="block text-slate-500">{sub.executionTimeMs || 0} ms</span>
                            </div>
                          </div>

                          <div className="flex items-center justify-between pt-1 border-t border-slate-800/60 mt-0.5">
                            <div className="flex items-center gap-2">
                              <span className="px-1.5 py-0.5 rounded bg-slate-900 border border-slate-800 text-[10px] font-mono text-slate-400">
                                {sub.language}
                              </span>
                              {sub.hasAnalysis && (
                                <span className="inline-flex items-center gap-1 px-1.5 py-0.5 rounded-full bg-purple-500/10 text-purple-400 border border-purple-500/20 text-[10px] font-medium">
                                  <Sparkles className="w-2.5 h-2.5" />
                                  AI Analyzed
                                </span>
                              )}
                            </div>

                            <div className="flex items-center gap-3">
                              <button
                                type="button"
                                onClick={(e) => handleLoadCode(sub.id, e)}
                                className="inline-flex items-center gap-1 text-[11px] text-indigo-400 hover:text-indigo-300 font-medium hover:underline"
                                title="Restore code into editor"
                              >
                                <Code2 className="w-3 h-3" />
                                Load into Editor
                              </button>
                              <Link
                                to={`/submissions/${sub.id}`}
                                onClick={(e) => e.stopPropagation()}
                                className="inline-flex items-center gap-1 text-[11px] text-slate-400 hover:text-slate-200"
                                title="View submission details"
                              >
                                <ExternalLink className="w-3 h-3" />
                                Details
                              </Link>
                            </div>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Right Column: Code Editor + Live Results Console (7 cols) */}
        <div className="lg:col-span-7 flex flex-col space-y-4">
          {/* Rate limit / Error Banner */}
          {submitError && (
            <Alert variant="error" className="py-2.5">
              {submitError}
            </Alert>
          )}

          {/* Monaco Code Editor */}
          <div className="min-h-[440px]">
            <CodeEditor
              code={code}
              onChange={setCode}
              language={language}
              onLanguageChange={handleLanguageChange}
              onReset={handleResetCode}
              onSubmit={handleSubmit}
              loading={evaluating}
              height="440px"
            />
          </div>

          {/* Execution Results Panel */}
          <div>
            <SubmissionResultPanel
              submission={latestSubmission}
              loading={evaluating}
              error={submitError}
            />
          </div>

          {/* AI Analysis Panel */}
          {latestSubmission && !evaluating && (
            <div>
              <AiAnalysisPanel
                submissionId={latestSubmission.id}
                verdict={latestSubmission.status}
                language={language}
                initialAnalysis={latestSubmission.analysis}
              />
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
