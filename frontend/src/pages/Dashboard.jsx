import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { dashboardApi } from '../api/dashboardApi';
import { useAuth } from '../context/AuthContext';
import Card from '../components/common/Card';
import Button from '../components/common/Button';
import Spinner from '../components/common/Spinner';
import Alert from '../components/common/Alert';
import DifficultyBadge from '../components/problem/DifficultyBadge';
import {
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  AreaChart,
  Area,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
} from 'recharts';
import {
  Code2,
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Flame,
  Clock,
  Cpu,
  ArrowRight,
  Sparkles,
  Award,
  TrendingUp,
  BrainCircuit,
  BookOpen,
  Calendar,
  Layers,
  RotateCcw,
} from 'lucide-react';

const DIFFICULTY_COLORS = {
  EASY: '#10b981', // emerald-500
  MEDIUM: '#f59e0b', // amber-500
  HARD: '#ef4444', // rose-500
};

export default function Dashboard() {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchStats = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await dashboardApi.getDashboardStats();
      if (res && res.success && res.data) {
        setStats(res.data);
      }
    } catch (err) {
      setError(
        err.response?.data?.message || err.message || 'Failed to load dashboard metrics.'
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchStats();
  }, []);

  if (loading) {
    return (
      <div className="min-h-[70vh] flex items-center justify-center">
        <Spinner size="lg" label="Loading your personalized dashboard..." />
      </div>
    );
  }

  if (error || !stats) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-16">
        <Alert variant="error" className="mb-4">
          {error || 'Unable to load dashboard statistics.'}
        </Alert>
        <Button variant="secondary" icon={RotateCcw} onClick={fetchStats}>
          Retry Loading
        </Button>
      </div>
    );
  }

  const {
    totalSubmissions,
    problemsSolved,
    totalProblems,
    acceptanceRate,
    solvedByDifficulty = [],
    solvedByTag = [],
    submissionsPerDay = [],
    currentStreak,
    longestStreak,
    recentActivity = [],
    commonMistakes = [],
    suggestedProblem,
  } = stats;

  const solvedPercentage =
    totalProblems > 0 ? Math.round((problemsSolved / totalProblems) * 100) : 0;

  // Prepare difficulty donut data
  const difficultyPieData = solvedByDifficulty.map((item) => ({
    name: item.difficulty,
    value: item.solvedCount,
    total: item.totalCount,
    color: DIFFICULTY_COLORS[item.difficulty] || '#6366f1',
  }));

  // Top 5 tags for mastery bar chart
  const topTagsData = solvedByTag.slice(0, 6).map((item) => ({
    tag: item.tag,
    solved: item.solvedCount,
    total: item.totalCount,
  }));

  // Format 30-day activity date for axis display (e.g. "Nov 10")
  const formattedActivityData = submissionsPerDay.map((item) => {
    const parts = item.date.split('-');
    const month = parseInt(parts[1], 10);
    const day = parseInt(parts[2], 10);
    const dateObj = new Date(item.date + 'T00:00:00Z');
    const label = dateObj.toLocaleDateString(undefined, {
      month: 'short',
      day: 'numeric',
      timeZone: 'UTC',
    });
    return {
      date: item.date,
      label,
      submissions: item.count,
    };
  });

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* 1. Header / Welcome Banner */}
      <div className="relative overflow-hidden rounded-2xl bg-gradient-to-r from-indigo-950 via-slate-900 to-slate-900 border border-indigo-500/30 p-6 sm:p-8 shadow-2xl">
        <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/10 border border-indigo-500/30 text-indigo-300 text-xs font-semibold">
              <Sparkles className="w-3.5 h-3.5 text-indigo-400" />
              <span>DSA Assessment & AI Diagnosis</span>
            </div>
            <h1 className="text-2xl sm:text-3xl font-extrabold text-white tracking-tight">
              Welcome back, <span className="text-indigo-400">{user?.name}</span>!
            </h1>
            <p className="text-sm text-slate-300 max-w-2xl leading-relaxed">
              Track your algorithmic performance, review runtime feedback, and maintain your practice consistency.
            </p>
          </div>

          <div className="flex items-center gap-3">
            <Link to="/problems">
              <Button variant="primary" icon={ArrowRight}>
                Practice Problems
              </Button>
            </Link>
          </div>
        </div>

        {/* Decorative background glow */}
        <div className="absolute -top-24 -right-24 w-80 h-80 bg-indigo-500/10 rounded-full blur-3xl pointer-events-none" />
      </div>

      {/* 2. Top Metric Cards Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        {/* Metric 1: Problems Solved */}
        <Card className="hover:border-slate-700 transition-all shadow-md">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">
              Problems Solved
            </span>
            <div className="p-2.5 rounded-xl bg-emerald-500/10 text-emerald-400 border border-emerald-500/20">
              <CheckCircle2 className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-extrabold text-white">{problemsSolved}</span>
            <span className="text-xs text-slate-400">/ {totalProblems} available</span>
          </div>
          <div className="mt-3">
            <div className="w-full bg-slate-800 rounded-full h-1.5 overflow-hidden">
              <div
                className="bg-emerald-500 h-1.5 rounded-full transition-all duration-500"
                style={{ width: `${Math.min(100, solvedPercentage)}%` }}
              />
            </div>
            <span className="text-[11px] text-slate-400 mt-1 block">
              {solvedPercentage}% completion rate
            </span>
          </div>
        </Card>

        {/* Metric 2: Acceptance Rate */}
        <Card className="hover:border-slate-700 transition-all shadow-md">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">
              Acceptance Rate
            </span>
            <div className="p-2.5 rounded-xl bg-indigo-500/10 text-indigo-400 border border-indigo-500/20">
              <TrendingUp className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-extrabold text-white">{acceptanceRate}%</span>
          </div>
          <p className="text-[11px] text-slate-400 mt-3">
            Calculated across <span className="text-slate-200 font-semibold">{totalSubmissions}</span> total submissions
          </p>
        </Card>

        {/* Metric 3: Active Streak */}
        <Card className="hover:border-slate-700 transition-all shadow-md">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">
              Practice Streak
            </span>
            <div
              className={`p-2.5 rounded-xl border ${
                currentStreak > 0
                  ? 'bg-amber-500/10 text-amber-400 border-amber-500/20'
                  : 'bg-slate-800 text-slate-500 border-slate-700'
              }`}
            >
              <Flame className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-extrabold text-white">{currentStreak}</span>
            <span className="text-xs text-slate-400">
              {currentStreak === 1 ? 'day active' : 'days active'}
            </span>
          </div>
          <p className="text-[11px] text-slate-400 mt-3 flex items-center gap-1.5">
            <Award className="w-3.5 h-3.5 text-amber-400" />
            <span>Longest streak: <strong className="text-slate-200">{longestStreak} days</strong></span>
          </p>
        </Card>

        {/* Metric 4: Total Evaluations */}
        <Card className="hover:border-slate-700 transition-all shadow-md">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">
              Total Submissions
            </span>
            <div className="p-2.5 rounded-xl bg-purple-500/10 text-purple-400 border border-purple-500/20">
              <Code2 className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-extrabold text-white">{totalSubmissions}</span>
            <span className="text-xs text-slate-400">runs evaluated</span>
          </div>
          <p className="text-[11px] text-slate-400 mt-3 flex items-center gap-1">
            <Sparkles className="w-3.5 h-3.5 text-purple-400" />
            <span>Sandboxed test execution active</span>
          </p>
        </Card>
      </div>

      {/* 3. Continue Practicing Suggestion Card */}
      {suggestedProblem ? (
        <div className="p-5 sm:p-6 rounded-2xl bg-gradient-to-r from-slate-900 via-indigo-950/30 to-slate-900 border border-indigo-500/30 shadow-xl flex flex-col md:flex-row md:items-center justify-between gap-5">
          <div className="space-y-2">
            <div className="flex items-center gap-2">
              <span className="inline-flex items-center gap-1 text-[11px] font-bold uppercase tracking-wider text-indigo-400 bg-indigo-500/10 border border-indigo-500/20 px-2 py-0.5 rounded">
                <BookOpen className="w-3 h-3" />
                Recommended Next Step
              </span>
              <DifficultyBadge difficulty={suggestedProblem.difficulty} size="sm" />
            </div>
            <h3 className="text-lg font-bold text-white flex items-center gap-2">
              <span>#{suggestedProblem.id}</span>
              <span>{suggestedProblem.title}</span>
            </h3>
            {suggestedProblem.tags && suggestedProblem.tags.length > 0 && (
              <div className="flex flex-wrap gap-1.5 pt-1">
                {suggestedProblem.tags.map((t) => (
                  <span
                    key={t}
                    className="text-[10px] font-medium px-2 py-0.5 rounded bg-slate-800 text-slate-300 border border-slate-700"
                  >
                    {t}
                  </span>
                ))}
              </div>
            )}
          </div>

          <Link to={`/problems/${suggestedProblem.slug}`} className="shrink-0">
            <Button variant="primary" icon={ArrowRight}>
              Solve Problem
            </Button>
          </Link>
        </div>
      ) : totalProblems > 0 && problemsSolved >= totalProblems ? (
        <div className="p-5 rounded-2xl bg-emerald-950/30 border border-emerald-500/30 text-center space-y-1">
          <h4 className="text-sm font-bold text-emerald-400">🎉 All Catalog Problems Solved!</h4>
          <p className="text-xs text-slate-300">
            Outstanding achievement! Revisit previous problems to optimize time and space complexity with AI guidance.
          </p>
        </div>
      ) : null}

      {/* 4. Charts Section: 30-Day Activity & Difficulty Breakdown */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* 30-Day Activity Area Chart (8 cols) */}
        <div className="lg:col-span-8 p-5 sm:p-6 rounded-2xl bg-slate-900 border border-slate-800 shadow-xl space-y-4">
          <div className="flex items-center justify-between border-b border-slate-800 pb-3">
            <div>
              <h3 className="text-sm font-bold text-white flex items-center gap-2">
                <Calendar className="w-4 h-4 text-indigo-400" />
                Submission Activity (Last 30 Days)
              </h3>
              <p className="text-xs text-slate-400 mt-0.5">
                Daily evaluation consistency and volume
              </p>
            </div>
            <span className="text-xs font-semibold text-slate-400">
              Total: {formattedActivityData.reduce((acc, c) => acc + c.submissions, 0)} runs
            </span>
          </div>

          <div className="h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={formattedActivityData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                <defs>
                  <linearGradient id="activityGradient" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#6366f1" stopOpacity={0.4} />
                    <stop offset="95%" stopColor="#6366f1" stopOpacity={0.0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" vertical={false} />
                <XAxis
                  dataKey="label"
                  stroke="#64748b"
                  fontSize={11}
                  tickLine={false}
                  interval={4}
                />
                <YAxis stroke="#64748b" fontSize={11} tickLine={false} allowDecimals={false} />
                <Tooltip
                  content={({ active, payload, label }) => {
                    if (active && payload && payload.length) {
                      return (
                        <div className="p-2.5 rounded-lg bg-slate-950 border border-slate-800 shadow-xl text-xs space-y-1">
                          <p className="font-semibold text-slate-300">{payload[0].payload.date}</p>
                          <p className="text-indigo-400 font-bold">
                            {payload[0].value} {payload[0].value === 1 ? 'submission' : 'submissions'}
                          </p>
                        </div>
                      );
                    }
                    return null;
                  }}
                />
                <Area
                  type="monotone"
                  dataKey="submissions"
                  stroke="#6366f1"
                  strokeWidth={2}
                  fillOpacity={1}
                  fill="url(#activityGradient)"
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Difficulty Breakdown Donut Chart (4 cols) */}
        <div className="lg:col-span-4 p-5 sm:p-6 rounded-2xl bg-slate-900 border border-slate-800 shadow-xl flex flex-col justify-between space-y-4">
          <div className="border-b border-slate-800 pb-3">
            <h3 className="text-sm font-bold text-white flex items-center gap-2">
              <Layers className="w-4 h-4 text-emerald-400" />
              Difficulty Breakdown
            </h3>
            <p className="text-xs text-slate-400 mt-0.5">Problems solved by tier</p>
          </div>

          <div className="h-48 w-full flex items-center justify-center relative">
            {problemsSolved === 0 ? (
              <div className="text-center text-xs text-slate-500">
                <p>No solved problems yet.</p>
                <p className="text-[11px] text-slate-600 mt-1">Start with an Easy problem!</p>
              </div>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={difficultyPieData}
                    cx="50%"
                    cy="50%"
                    innerRadius={50}
                    outerRadius={70}
                    paddingAngle={4}
                    dataKey="value"
                  >
                    {difficultyPieData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip
                    content={({ active, payload }) => {
                      if (active && payload && payload.length) {
                        const item = payload[0].payload;
                        return (
                          <div className="p-2 rounded bg-slate-950 border border-slate-800 text-xs">
                            <span className="font-bold text-white">{item.name}: </span>
                            <span className="text-slate-300">
                              {item.value} / {item.total} solved
                            </span>
                          </div>
                        );
                      }
                      return null;
                    }}
                  />
                </PieChart>
              </ResponsiveContainer>
            )}
          </div>

          {/* Difficulty Stat Breakdown Legend Cards */}
          <div className="grid grid-cols-3 gap-2 pt-2 border-t border-slate-800/80">
            {solvedByDifficulty.map((d) => {
              const color = DIFFICULTY_COLORS[d.difficulty] || '#6366f1';
              return (
                <div
                  key={d.difficulty}
                  className="p-2 rounded-xl bg-slate-950/60 border border-slate-800 text-center"
                >
                  <span
                    className="text-[10px] font-bold block uppercase"
                    style={{ color }}
                  >
                    {d.difficulty}
                  </span>
                  <span className="text-xs font-bold text-white block mt-0.5">
                    {d.solvedCount} <span className="text-[10px] font-normal text-slate-500">/ {d.totalCount}</span>
                  </span>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      {/* 5. Topic Mastery & AI Common Mistakes Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Topic Mastery Progress List (7 cols) */}
        <div className="lg:col-span-7 p-5 sm:p-6 rounded-2xl bg-slate-900 border border-slate-800 shadow-xl space-y-4">
          <div className="border-b border-slate-800 pb-3">
            <h3 className="text-sm font-bold text-white flex items-center gap-2">
              <BrainCircuit className="w-4 h-4 text-purple-400" />
              Topic & Tag Mastery
            </h3>
            <p className="text-xs text-slate-400 mt-0.5">
              Performance breakdown across data structures and patterns
            </p>
          </div>

          {topTagsData.length === 0 ? (
            <div className="py-8 text-center text-xs text-slate-500">
              No tag data available yet.
            </div>
          ) : (
            <div className="space-y-3 pt-1">
              {topTagsData.map((item) => {
                const percent =
                  item.total > 0 ? Math.round((item.solved / item.total) * 100) : 0;
                return (
                  <div key={item.tag} className="space-y-1">
                    <div className="flex items-center justify-between text-xs">
                      <span className="font-semibold text-slate-200">{item.tag}</span>
                      <span className="text-slate-400 text-[11px]">
                        {item.solved} / {item.total} Solved ({percent}%)
                      </span>
                    </div>
                    <div className="w-full bg-slate-800/80 rounded-full h-2 overflow-hidden">
                      <div
                        className="bg-gradient-to-r from-indigo-500 to-purple-500 h-2 rounded-full transition-all duration-500"
                        style={{ width: `${percent}%` }}
                      />
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* AI Identified Common Mistakes Card (5 cols) */}
        <div className="lg:col-span-5 p-5 sm:p-6 rounded-2xl bg-slate-900 border border-slate-800 shadow-xl flex flex-col justify-between space-y-4">
          <div className="border-b border-slate-800 pb-3">
            <h3 className="text-sm font-bold text-white flex items-center gap-2">
              <Sparkles className="w-4 h-4 text-purple-400" />
              Common Mistakes Identified by AI
            </h3>
            <p className="text-xs text-slate-400 mt-0.5">
              Patterns detected across your evaluated submissions
            </p>
          </div>

          <div className="flex-1 space-y-2.5">
            {commonMistakes.length === 0 ? (
              <div className="py-8 text-center text-xs text-slate-500 space-y-2">
                <div className="p-3 w-10 h-10 mx-auto rounded-full bg-slate-800 text-slate-400 flex items-center justify-center">
                  <Sparkles className="w-5 h-5" />
                </div>
                <p>No recurring failure patterns recorded yet.</p>
                <p className="text-[11px] text-slate-600">
                  When you submit code and analyze errors with AI, your common logic bugs will appear here.
                </p>
              </div>
            ) : (
              commonMistakes.map((m, idx) => (
                <div
                  key={idx}
                  className="p-3 rounded-xl bg-slate-950/70 border border-slate-800/80 flex items-center justify-between gap-3 text-xs"
                >
                  <div className="flex items-center gap-2">
                    <span className="w-5 h-5 rounded-full bg-purple-500/10 text-purple-400 border border-purple-500/20 font-bold flex items-center justify-center text-[10px] shrink-0">
                      {idx + 1}
                    </span>
                    <span className="text-slate-300 font-medium">{m.mistake}</span>
                  </div>
                  <span className="px-2 py-0.5 rounded-full bg-slate-800 text-slate-400 border border-slate-700 text-[10px] font-semibold shrink-0">
                    {m.count} {m.count === 1 ? 'time' : 'times'}
                  </span>
                </div>
              ))
            )}
          </div>

          <div className="p-3 rounded-xl bg-indigo-950/20 border border-indigo-500/20 text-[11px] text-indigo-300 flex items-center gap-2">
            <Sparkles className="w-4 h-4 text-indigo-400 shrink-0" />
            <span>Use AI analysis in the workspace to get step-by-step guidance on algorithmic errors.</span>
          </div>
        </div>
      </div>

      {/* 6. Recent Activity Table */}
      <div className="p-5 sm:p-6 rounded-2xl bg-slate-900 border border-slate-800 shadow-xl space-y-4">
        <div className="flex items-center justify-between border-b border-slate-800 pb-3">
          <div>
            <h3 className="text-sm font-bold text-white flex items-center gap-2">
              <Clock className="w-4 h-4 text-indigo-400" />
              Recent Submission Activity
            </h3>
            <p className="text-xs text-slate-400 mt-0.5">Your last 10 sandbox executions</p>
          </div>
          <Link
            to="/submissions"
            className="text-xs font-semibold text-indigo-400 hover:text-indigo-300 transition-colors"
          >
            View all submissions &rarr;
          </Link>
        </div>

        {recentActivity.length === 0 ? (
          <div className="py-12 text-center text-xs text-slate-500 space-y-3">
            <p>You haven't submitted any code yet.</p>
            <Link to="/problems">
              <Button variant="primary" size="sm">
                Start Your First Problem
              </Button>
            </Link>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-950/60 text-slate-400 uppercase text-[10px] font-bold tracking-wider border-b border-slate-800">
                <tr>
                  <th className="py-3 px-3">Verdict</th>
                  <th className="py-3 px-3">Problem</th>
                  <th className="py-3 px-3">Language</th>
                  <th className="py-3 px-3">Runtime</th>
                  <th className="py-3 px-3">Memory</th>
                  <th className="py-3 px-3">Date</th>
                  <th className="py-3 px-3 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {recentActivity.map((sub) => {
                  const isAcc = sub.status === 'ACCEPTED';
                  const isCompile = sub.status === 'COMPILATION_ERROR';
                  return (
                    <tr
                      key={sub.id}
                      className="hover:bg-slate-800/40 transition-colors group"
                    >
                      <td className="py-3 px-3">
                        <span
                          className={`inline-flex items-center gap-1.5 font-bold ${
                            isAcc
                              ? 'text-emerald-400'
                              : isCompile
                              ? 'text-amber-400'
                              : 'text-rose-400'
                          }`}
                        >
                          {isAcc ? (
                            <CheckCircle2 className="w-3.5 h-3.5 shrink-0" />
                          ) : isCompile ? (
                            <AlertTriangle className="w-3.5 h-3.5 shrink-0" />
                          ) : (
                            <XCircle className="w-3.5 h-3.5 shrink-0" />
                          )}
                          {sub.status}
                        </span>
                      </td>

                      <td className="py-3 px-3">
                        <Link
                          to={`/problems/${sub.problemSlug}`}
                          className="font-semibold text-white group-hover:text-indigo-400 transition-colors"
                        >
                          {sub.problemTitle}
                        </Link>
                      </td>

                      <td className="py-3 px-3">
                        <span className="px-1.5 py-0.5 rounded bg-slate-800 border border-slate-700 text-[10px] font-mono text-slate-300">
                          {sub.language}
                        </span>
                      </td>

                      <td className="py-3 px-3 text-slate-400">
                        {sub.executionTimeMs != null ? `${sub.executionTimeMs} ms` : '—'}
                      </td>

                      <td className="py-3 px-3 text-slate-400">
                        {sub.memoryUsedKb != null
                          ? `${Math.round(sub.memoryUsedKb / 1024)} MB`
                          : '—'}
                      </td>

                      <td className="py-3 px-3 text-slate-400">
                        {new Date(sub.createdAt).toLocaleDateString(undefined, {
                          month: 'short',
                          day: 'numeric',
                          hour: '2-digit',
                          minute: '2-digit',
                        })}
                      </td>

                      <td className="py-3 px-3 text-right">
                        <div className="flex items-center justify-end gap-2">
                          {sub.hasAnalysis && (
                            <span className="inline-flex items-center gap-1 px-1.5 py-0.5 rounded-full bg-purple-500/10 text-purple-400 border border-purple-500/20 text-[10px] font-medium">
                              <Sparkles className="w-2.5 h-2.5" />
                              AI
                            </span>
                          )}
                          <Link
                            to={`/submissions/${sub.id}`}
                            className="text-indigo-400 hover:text-indigo-300 font-medium inline-flex items-center gap-1"
                          >
                            Details &rarr;
                          </Link>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
