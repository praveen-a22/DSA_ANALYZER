import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { submissionApi } from '../api/submissionApi';
import { problemApi } from '../api/problemApi';
import Button from '../components/common/Button';
import Spinner from '../components/common/Spinner';
import Alert from '../components/common/Alert';
import {
  History,
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Clock,
  Cpu,
  Sparkles,
  ArrowRight,
  Filter,
  RotateCcw,
  ChevronLeft,
  ChevronRight,
  Code2,
} from 'lucide-react';

export default function SubmissionHistory() {
  const navigate = useNavigate();

  // State
  const [submissions, setSubmissions] = useState([]);
  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Filter & Pagination State
  const [selectedProblemId, setSelectedProblemId] = useState('');
  const [selectedStatus, setSelectedStatus] = useState('ALL');
  const [selectedDateRange, setSelectedDateRange] = useState('ALL');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);

  // Fetch problems list for filter dropdown once
  useEffect(() => {
    const fetchProblemsList = async () => {
      try {
        const res = await problemApi.getProblems(0, 100);
        if (res && res.success && res.data) {
          setProblems(res.data.content || []);
        }
      } catch (err) {
        console.error('Failed to load problems filter list', err);
      }
    };
    fetchProblemsList();
  }, []);

  // Fetch submissions with filters
  const fetchSubmissions = async () => {
    setLoading(true);
    setError('');

    // Compute dateFrom ISO string if date filter is set
    let dateFrom = undefined;
    if (selectedDateRange === 'TODAY') {
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      dateFrom = today.toISOString();
    } else if (selectedDateRange === '7D') {
      const d = new Date();
      d.setDate(d.getDate() - 7);
      dateFrom = d.toISOString();
    } else if (selectedDateRange === '30D') {
      const d = new Date();
      d.setDate(d.getDate() - 30);
      dateFrom = d.toISOString();
    }

    try {
      const params = {
        page,
        size: 10,
        problemId: selectedProblemId || undefined,
        status: selectedStatus !== 'ALL' ? selectedStatus : undefined,
        dateFrom,
      };

      const res = await submissionApi.getSubmissions(params);
      if (res && res.success && res.data) {
        setSubmissions(res.data.content || []);
        setTotalPages(res.data.totalPages || 1);
        setTotalElements(res.data.totalElements || 0);
      }
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Failed to load submissions history.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSubmissions();
  }, [page, selectedProblemId, selectedStatus, selectedDateRange]);

  const handleResetFilters = () => {
    setSelectedProblemId('');
    setSelectedStatus('ALL');
    setSelectedDateRange('ALL');
    setPage(0);
  };

  const getStatusBadge = (status) => {
    switch (status) {
      case 'ACCEPTED':
        return (
          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-bold bg-emerald-500/10 text-emerald-400 border border-emerald-500/20">
            <CheckCircle2 className="w-3.5 h-3.5" />
            Accepted
          </span>
        );
      case 'WRONG_ANSWER':
        return (
          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-bold bg-rose-500/10 text-rose-400 border border-rose-500/20">
            <XCircle className="w-3.5 h-3.5" />
            Wrong Answer
          </span>
        );
      case 'COMPILATION_ERROR':
        return (
          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-bold bg-amber-500/10 text-amber-400 border border-amber-500/20">
            <AlertTriangle className="w-3.5 h-3.5" />
            Compile Error
          </span>
        );
      case 'TIME_LIMIT_EXCEEDED':
        return (
          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-bold bg-orange-500/10 text-orange-400 border border-orange-500/20">
            <Clock className="w-3.5 h-3.5" />
            TLE
          </span>
        );
      case 'MEMORY_LIMIT_EXCEEDED':
        return (
          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-bold bg-purple-500/10 text-purple-400 border border-purple-500/20">
            <Cpu className="w-3.5 h-3.5" />
            MLE
          </span>
        );
      default:
        return (
          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-bold bg-slate-800 text-slate-300 border border-slate-700">
            {status}
          </span>
        );
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      {/* Page Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-800 pb-5">
        <div>
          <h1 className="text-2xl font-extrabold text-white flex items-center gap-2.5">
            <History className="w-6 h-6 text-indigo-400" />
            Submission History
          </h1>
          <p className="text-xs text-slate-400 mt-1">
            Review your past code evaluations, benchmark metrics, and saved AI analyses.
          </p>
        </div>
        <div className="text-xs text-slate-400 bg-slate-900 border border-slate-800 px-3 py-1.5 rounded-lg self-start sm:self-center">
          Total Submissions: <strong className="text-white">{totalElements}</strong>
        </div>
      </div>

      {/* Filter Toolbar */}
      <div className="p-4 rounded-xl bg-slate-900/90 border border-slate-800 shadow-md flex flex-wrap items-center justify-between gap-4">
        <div className="flex flex-wrap items-center gap-3">
          <div className="flex items-center gap-1.5 text-xs text-slate-400">
            <Filter className="w-3.5 h-3.5 text-slate-500" />
            <span className="font-semibold">Filter by:</span>
          </div>

          {/* Problem Filter */}
          <select
            value={selectedProblemId}
            onChange={(e) => {
              setSelectedProblemId(e.target.value);
              setPage(0);
            }}
            className="bg-slate-950 border border-slate-700 text-slate-200 rounded-lg px-3 py-1.5 text-xs focus:ring-1 focus:ring-indigo-500 focus:outline-none"
          >
            <option value="">All Problems</option>
            {problems.map((p) => (
              <option key={p.id} value={p.id}>
                #{p.id} - {p.title}
              </option>
            ))}
          </select>

          {/* Status Filter */}
          <select
            value={selectedStatus}
            onChange={(e) => {
              setSelectedStatus(e.target.value);
              setPage(0);
            }}
            className="bg-slate-950 border border-slate-700 text-slate-200 rounded-lg px-3 py-1.5 text-xs focus:ring-1 focus:ring-indigo-500 focus:outline-none"
          >
            <option value="ALL">All Statuses</option>
            <option value="ACCEPTED">Accepted</option>
            <option value="WRONG_ANSWER">Wrong Answer</option>
            <option value="COMPILATION_ERROR">Compilation Error</option>
            <option value="TIME_LIMIT_EXCEEDED">Time Limit Exceeded</option>
            <option value="MEMORY_LIMIT_EXCEEDED">Memory Limit Exceeded</option>
            <option value="RUNTIME_ERROR">Runtime Error</option>
          </select>

          {/* Date Range Filter */}
          <select
            value={selectedDateRange}
            onChange={(e) => {
              setSelectedDateRange(e.target.value);
              setPage(0);
            }}
            className="bg-slate-950 border border-slate-700 text-slate-200 rounded-lg px-3 py-1.5 text-xs focus:ring-1 focus:ring-indigo-500 focus:outline-none"
          >
            <option value="ALL">All Time</option>
            <option value="TODAY">Today</option>
            <option value="7D">Past 7 Days</option>
            <option value="30D">Past 30 Days</option>
          </select>
        </div>

        {/* Reset Button */}
        {(selectedProblemId || selectedStatus !== 'ALL' || selectedDateRange !== 'ALL') && (
          <button
            type="button"
            onClick={handleResetFilters}
            className="flex items-center gap-1 text-xs text-indigo-400 hover:text-indigo-300 transition-colors"
          >
            <RotateCcw className="w-3 h-3" />
            Reset Filters
          </button>
        )}
      </div>

      {error && <Alert variant="error">{error}</Alert>}

      {/* Submissions Table */}
      <div className="bg-slate-900 rounded-xl border border-slate-800 overflow-hidden shadow-xl">
        {loading ? (
          <div className="py-20 flex justify-center">
            <Spinner size="lg" label="Loading submissions..." />
          </div>
        ) : submissions.length === 0 ? (
          <div className="text-center py-20 px-4 space-y-3">
            <div className="inline-block p-3 rounded-full bg-slate-800 text-slate-400">
              <History className="w-8 h-8" />
            </div>
            <h3 className="text-sm font-bold text-white">No Submissions Found</h3>
            <p className="text-xs text-slate-400 max-w-sm mx-auto">
              No matching submission records were found. Try clearing your filters or solving a problem!
            </p>
            <Link to="/problems" className="inline-block pt-2">
              <Button variant="primary" size="sm" icon={Code2}>
                Browse Problems
              </Button>
            </Link>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-950/80 text-slate-400 uppercase tracking-wider text-[10px] border-b border-slate-800">
                <tr>
                  <th className="px-5 py-3.5">Problem</th>
                  <th className="px-5 py-3.5">Verdict</th>
                  <th className="px-5 py-3.5">Passed</th>
                  <th className="px-5 py-3.5">Runtime</th>
                  <th className="px-5 py-3.5">Memory</th>
                  <th className="px-5 py-3.5">Language</th>
                  <th className="px-5 py-3.5">AI Analysis</th>
                  <th className="px-5 py-3.5">Date</th>
                  <th className="px-5 py-3.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60 text-slate-300">
                {submissions.map((sub) => (
                  <tr
                    key={sub.id}
                    className="hover:bg-slate-800/40 transition-colors cursor-pointer"
                    onClick={() => navigate(`/submissions/${sub.id}`)}
                  >
                    {/* Problem */}
                    <td className="px-5 py-4 font-semibold text-white">
                      <Link
                        to={`/problems/${sub.problemSlug}`}
                        onClick={(e) => e.stopPropagation()}
                        className="hover:text-indigo-400 transition-colors flex items-center gap-1.5"
                      >
                        <span>#{sub.problemId}</span>
                        <span>{sub.problemTitle}</span>
                      </Link>
                    </td>

                    {/* Verdict */}
                    <td className="px-5 py-4">{getStatusBadge(sub.status)}</td>

                    {/* Test Cases Passed */}
                    <td className="px-5 py-4 font-mono text-slate-300">
                      {sub.passedTestCases} / {sub.totalTestCases}
                    </td>

                    {/* Runtime */}
                    <td className="px-5 py-4 text-slate-300 font-mono">
                      {sub.executionTimeMs != null ? `${sub.executionTimeMs} ms` : '—'}
                    </td>

                    {/* Memory */}
                    <td className="px-5 py-4 text-slate-300 font-mono">
                      {sub.memoryUsedKb != null
                        ? `${Math.round(sub.memoryUsedKb / 1024)} MB`
                        : '—'}
                    </td>

                    {/* Language */}
                    <td className="px-5 py-4 text-slate-400 font-mono">{sub.language}</td>

                    {/* Has AI Analysis Badge */}
                    <td className="px-5 py-4">
                      {sub.hasAnalysis ? (
                        <span className="inline-flex items-center gap-1 text-[11px] font-bold text-indigo-400 bg-indigo-500/10 px-2.5 py-0.5 rounded-full border border-indigo-500/20">
                          <Sparkles className="w-3 h-3 text-indigo-400" />
                          Analyzed
                        </span>
                      ) : (
                        <span className="text-slate-600 text-[11px]">—</span>
                      )}
                    </td>

                    {/* Date */}
                    <td className="px-5 py-4 text-slate-400 text-[11px]">
                      {new Date(sub.createdAt).toLocaleString()}
                    </td>

                    {/* Action */}
                    <td className="px-5 py-4 text-right">
                      <Link
                        to={`/submissions/${sub.id}`}
                        onClick={(e) => e.stopPropagation()}
                        className="inline-flex items-center gap-1 text-indigo-400 hover:text-indigo-300 font-semibold"
                      >
                        <span>Details</span>
                        <ArrowRight className="w-3.5 h-3.5" />
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* Pagination Bar */}
        {totalPages > 1 && (
          <div className="flex items-center justify-between px-5 py-3.5 bg-slate-950/80 border-t border-slate-800 text-xs text-slate-400">
            <div>
              Showing page <strong className="text-white">{page + 1}</strong> of{' '}
              <strong className="text-white">{totalPages}</strong>
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                disabled={page === 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                className="px-2.5 py-1 rounded border border-slate-700 bg-slate-900 disabled:opacity-40 disabled:cursor-not-allowed hover:bg-slate-800 text-white flex items-center gap-1"
              >
                <ChevronLeft className="w-3.5 h-3.5" />
                Previous
              </button>
              <button
                type="button"
                disabled={page >= totalPages - 1}
                onClick={() => setPage((p) => p + 1)}
                className="px-2.5 py-1 rounded border border-slate-700 bg-slate-900 disabled:opacity-40 disabled:cursor-not-allowed hover:bg-slate-800 text-white flex items-center gap-1"
              >
                Next
                <ChevronRight className="w-3.5 h-3.5" />
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
