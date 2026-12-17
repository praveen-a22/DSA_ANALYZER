import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { problemApi } from '../api/problemApi';
import { useAuth } from '../context/AuthContext';
import DifficultyBadge from '../components/problem/DifficultyBadge';
import Button from '../components/common/Button';
import Card from '../components/common/Card';
import Spinner from '../components/common/Spinner';
import Alert from '../components/common/Alert';
import {
  ArrowLeft,
  Clock,
  Cpu,
  Code2,
  Copy,
  Check,
  Shield,
  Trash2,
  Terminal,
} from 'lucide-react';

export default function ProblemDetail() {
  const { idOrSlug } = useParams();
  const navigate = useNavigate();
  const { isAdmin } = useAuth();

  const [problem, setProblem] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [copiedIndex, setCopiedIndex] = useState(null);
  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    const fetchDetail = async () => {
      setLoading(true);
      setError('');
      try {
        const response = await problemApi.getProblem(idOrSlug);
        if (response && response.success && response.data) {
          setProblem(response.data);
        }
      } catch (err) {
        setError(err.response?.data?.message || err.message || 'Problem not found');
      } finally {
        setLoading(false);
      }
    };
    fetchDetail();
  }, [idOrSlug]);

  const copyToClipboard = (text, index) => {
    navigator.clipboard.writeText(text);
    setCopiedIndex(index);
    setTimeout(() => setCopiedIndex(null), 2000);
  };

  const handleDelete = async () => {
    if (!window.confirm(`Are you sure you want to delete problem "${problem.title}"?`)) {
      return;
    }
    setDeleting(true);
    try {
      await problemApi.deleteProblem(problem.id);
      navigate('/problems');
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to delete problem');
      setDeleting(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-[60vh] flex items-center justify-center">
        <Spinner size="lg" label="Loading problem details..." />
      </div>
    );
  }

  if (error || !problem) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-12">
        <Alert variant="error" className="mb-4">
          {error || 'Problem not found'}
        </Alert>
        <Link to="/problems">
          <Button variant="secondary" icon={ArrowLeft}>
            Back to Problems
          </Button>
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      {/* Top Navigation & Meta */}
      <div className="flex items-center justify-between flex-wrap gap-4">
        <Link to="/problems">
          <Button variant="ghost" size="sm" icon={ArrowLeft}>
            Back to Catalog
          </Button>
        </Link>

        {isAdmin && (
          <div className="flex items-center gap-2">
            <span className="inline-flex items-center gap-1 text-xs text-amber-400 bg-amber-500/10 px-2.5 py-1 rounded-md border border-amber-500/20">
              <Shield className="w-3.5 h-3.5" />
              Admin Mode (Viewing all {problem.totalTestCasesCount} test cases)
            </span>
            <Button
              variant="danger"
              size="sm"
              loading={deleting}
              onClick={handleDelete}
              icon={Trash2}
            >
              Delete
            </Button>
          </div>
        )}
      </div>

      {/* Main Problem Header */}
      <Card className="space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 border-b border-slate-800 pb-4">
          <div>
            <span className="text-xs font-mono text-slate-500 uppercase tracking-widest">
              Problem #{problem.id}
            </span>
            <h1 className="text-2xl sm:text-3xl font-extrabold text-white mt-1">
              {problem.title}
            </h1>
          </div>
          <div className="flex items-center gap-2">
            <DifficultyBadge difficulty={problem.difficulty} size="md" />
          </div>
        </div>

        {/* Tags & Execution Limits */}
        <div className="flex flex-wrap items-center justify-between gap-4 text-xs text-slate-400 pt-1">
          <div className="flex flex-wrap items-center gap-1.5">
            <span className="font-semibold text-slate-400 mr-1">Tags:</span>
            {problem.tags ? (
              problem.tags.split(',').map((tag, idx) => (
                <span
                  key={idx}
                  className="px-2.5 py-0.5 rounded-full bg-slate-800 text-slate-300 border border-slate-700/60"
                >
                  {tag.trim()}
                </span>
              ))
            ) : (
              <span>None</span>
            )}
          </div>

          <div className="flex items-center gap-4">
            <span className="flex items-center gap-1.5 text-slate-300">
              <Clock className="w-3.5 h-3.5 text-slate-400" />
              {problem.timeLimitMs} ms
            </span>
            <span className="flex items-center gap-1.5 text-slate-300">
              <Cpu className="w-3.5 h-3.5 text-slate-400" />
              {Math.round(problem.memoryLimitKb / 1024)} MB
            </span>
          </div>
        </div>
      </Card>

      {/* Problem Description */}
      <Card title="Problem Description">
        <div className="prose prose-invert max-w-none text-slate-200 text-sm leading-relaxed whitespace-pre-line space-y-4">
          {problem.description}
        </div>

        {/* Constraints */}
        {problem.constraints && (
          <div className="mt-6 pt-5 border-t border-slate-800 space-y-2">
            <h4 className="text-xs font-bold uppercase tracking-wider text-slate-400">
              Constraints
            </h4>
            <div className="p-3.5 rounded-lg bg-slate-950/60 border border-slate-800 text-xs font-mono text-slate-300 whitespace-pre-line">
              {problem.constraints}
            </div>
          </div>
        )}
      </Card>

      {/* Test Cases Section */}
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <h3 className="text-base font-bold text-white flex items-center gap-2">
            <Terminal className="w-4 h-4 text-indigo-400" />
            {isAdmin ? 'Test Cases (Admin View)' : 'Sample Test Cases'}
          </h3>
          <span className="text-xs text-slate-500">
            {problem.testCases?.length || 0} displayed ({problem.totalTestCasesCount} total in sandbox)
          </span>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {problem.testCases?.map((tc, index) => (
            <div
              key={tc.id || index}
              className="p-4 rounded-xl bg-slate-900 border border-slate-800 shadow-md space-y-3"
            >
              <div className="flex items-center justify-between text-xs">
                <span className="font-bold text-slate-300">
                  Case #{index + 1}{' '}
                  {tc.sample && (
                    <span className="ml-1 px-1.5 py-0.5 rounded text-[10px] bg-indigo-500/15 text-indigo-400 border border-indigo-500/30">
                      Sample
                    </span>
                  )}
                  {tc.hidden && (
                    <span className="ml-1 px-1.5 py-0.5 rounded text-[10px] bg-amber-500/15 text-amber-400 border border-amber-500/30">
                      Hidden
                    </span>
                  )}
                </span>
                <button
                  type="button"
                  onClick={() => copyToClipboard(tc.input, index)}
                  className="inline-flex items-center gap-1 text-[11px] text-slate-400 hover:text-slate-200 transition-colors"
                  title="Copy input"
                >
                  {copiedIndex === index ? (
                    <>
                      <Check className="w-3.5 h-3.5 text-emerald-400" />
                      <span className="text-emerald-400">Copied</span>
                    </>
                  ) : (
                    <>
                      <Copy className="w-3.5 h-3.5" />
                      <span>Copy Input</span>
                    </>
                  )}
                </button>
              </div>

              {/* Input */}
              <div className="space-y-1">
                <span className="text-[10px] font-semibold uppercase tracking-wider text-slate-500">
                  Input:
                </span>
                <pre className="p-2.5 rounded bg-slate-950 border border-slate-800 font-mono text-xs text-slate-200 overflow-x-auto whitespace-pre-wrap">
                  {tc.input}
                </pre>
              </div>

              {/* Expected Output */}
              <div className="space-y-1">
                <span className="text-[10px] font-semibold uppercase tracking-wider text-slate-500">
                  Expected Output:
                </span>
                <pre className="p-2.5 rounded bg-slate-950 border border-slate-800 font-mono text-xs text-emerald-400 overflow-x-auto whitespace-pre-wrap">
                  {tc.expectedOutput}
                </pre>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Action Footer Callout for Phase 6 */}
      <div className="p-6 rounded-2xl bg-gradient-to-r from-indigo-950/60 to-slate-900 border border-indigo-500/30 flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="space-y-1 text-center sm:text-left">
          <h4 className="text-sm font-bold text-white flex items-center gap-2 justify-center sm:justify-start">
            <Code2 className="w-4 h-4 text-indigo-400" />
            Ready to solve this problem?
          </h4>
          <p className="text-xs text-slate-400">
            Interactive Monaco C++ editor and real-time Judge0 sandbox execution will be enabled in Phase 6.
          </p>
        </div>
        <Button variant="primary" disabled icon={Code2}>
          Open Editor (Phase 6)
        </Button>
      </div>
    </div>
  );
}
