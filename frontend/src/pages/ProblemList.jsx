import React, { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { problemApi } from '../api/problemApi';
import { useAuth } from '../context/AuthContext';
import DifficultyBadge from '../components/problem/DifficultyBadge';
import AdminProblemModal from '../components/problem/AdminProblemModal';
import Button from '../components/common/Button';
import Card from '../components/common/Card';
import Spinner from '../components/common/Spinner';
import Alert from '../components/common/Alert';
import { Search, Plus, ArrowRight, ChevronLeft, ChevronRight, Layers, Tag } from 'lucide-react';

const COMMON_TAGS = ['All', 'Array', 'String', 'Hash Table', 'Dynamic Programming', 'Binary Search', 'Two Pointers', 'Stack', 'Math'];

export default function ProblemList() {
  const { isAdmin } = useAuth();

  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Filtering and pagination state
  const [difficulty, setDifficulty] = useState('');
  const [selectedTag, setSelectedTag] = useState('All');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // Admin Modal state
  const [isAddModalOpen, setIsAddModalOpen] = useState(false);

  const fetchProblems = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = {
        page,
        size: 10,
        sortBy: 'id',
        direction: 'asc',
      };
      if (difficulty) params.difficulty = difficulty;
      if (selectedTag && selectedTag !== 'All') params.tag = selectedTag;
      if (search.trim()) params.search = search.trim();

      const response = await problemApi.getProblems(params);
      if (response && response.success && response.data) {
        setProblems(response.data.content || []);
        setTotalPages(response.data.totalPages || 0);
        setTotalElements(response.data.totalElements || 0);
      }
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Failed to load problems.');
    } finally {
      setLoading(false);
    }
  }, [page, difficulty, selectedTag, search]);

  useEffect(() => {
    fetchProblems();
  }, [fetchProblems]);

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    setPage(0);
    fetchProblems();
  };

  const handleDifficultyClick = (diff) => {
    setDifficulty((prev) => (prev === diff ? '' : diff));
    setPage(0);
  };

  const handleTagClick = (tag) => {
    setSelectedTag(tag);
    setPage(0);
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      {/* Page Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white tracking-tight flex items-center gap-2">
            <Layers className="w-7 h-7 text-indigo-400" />
            DSA Problem Catalog
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Browse core algorithms and data structures ({totalElements} problems available)
          </p>
        </div>

        {isAdmin && (
          <Button
            variant="primary"
            onClick={() => setIsAddModalOpen(true)}
            icon={Plus}
          >
            Add New Problem
          </Button>
        )}
      </div>

      {/* Search and Filters Bar */}
      <Card className="p-4 space-y-4">
        <div className="flex flex-col md:flex-row gap-4">
          {/* Search Input */}
          <form onSubmit={handleSearchSubmit} className="flex-1 relative">
            <Search className="w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400" />
            <input
              type="text"
              placeholder="Search problems by title or keyword..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full pl-9 pr-24 py-2.5 rounded-lg bg-slate-950/60 border border-slate-800 text-slate-100 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <Button
              type="submit"
              size="sm"
              variant="secondary"
              className="absolute right-1.5 top-1/2 -translate-y-1/2"
            >
              Search
            </Button>
          </form>

          {/* Difficulty Filter Buttons */}
          <div className="flex items-center gap-1.5 shrink-0">
            <span className="text-xs font-semibold text-slate-400 mr-1 hidden lg:inline">Difficulty:</span>
            {['', 'EASY', 'MEDIUM', 'HARD'].map((diff) => (
              <button
                key={diff || 'ALL'}
                type="button"
                onClick={() => handleDifficultyClick(diff)}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-all ${
                  difficulty === diff
                    ? 'bg-indigo-600 text-white shadow-sm'
                    : 'bg-slate-800 text-slate-400 hover:text-white hover:bg-slate-700'
                }`}
              >
                {diff || 'All'}
              </button>
            ))}
          </div>
        </div>

        {/* Popular Tags Pills */}
        <div className="flex items-center gap-1.5 overflow-x-auto pb-1 pt-1 scrollbar-none text-xs">
          <Tag className="w-3.5 h-3.5 text-slate-500 shrink-0 mr-1" />
          {COMMON_TAGS.map((tag) => (
            <button
              key={tag}
              type="button"
              onClick={() => handleTagClick(tag)}
              className={`px-2.5 py-1 rounded-md shrink-0 font-medium transition-colors ${
                selectedTag === tag
                  ? 'bg-indigo-500/20 text-indigo-300 border border-indigo-500/40'
                  : 'bg-slate-950 text-slate-400 hover:text-slate-200 border border-slate-800'
              }`}
            >
              {tag}
            </button>
          ))}
        </div>
      </Card>

      {/* Problems Table / List */}
      {error && <Alert variant="error">{error}</Alert>}

      {loading ? (
        <div className="min-h-[40vh] flex items-center justify-center">
          <Spinner size="lg" label="Loading problems..." />
        </div>
      ) : problems.length === 0 ? (
        <Card className="py-16 text-center">
          <p className="text-slate-400 text-sm">No problems found matching your criteria.</p>
          <Button
            variant="ghost"
            size="sm"
            onClick={() => {
              setDifficulty('');
              setSelectedTag('All');
              setSearch('');
              setPage(0);
            }}
            className="mt-3 text-indigo-400"
          >
            Clear Filters
          </Button>
        </Card>
      ) : (
        <div className="overflow-hidden rounded-xl border border-slate-800/80 bg-slate-900/90 shadow-xl">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm text-slate-300">
              <thead className="bg-slate-950/60 text-xs font-semibold uppercase tracking-wider text-slate-400 border-b border-slate-800">
                <tr>
                  <th scope="col" className="px-6 py-4 w-16">#</th>
                  <th scope="col" className="px-6 py-4">Title</th>
                  <th scope="col" className="px-6 py-4">Difficulty</th>
                  <th scope="col" className="px-6 py-4">Tags</th>
                  <th scope="col" className="px-6 py-4 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {problems.map((prob) => (
                  <tr
                    key={prob.id}
                    className="hover:bg-slate-800/40 transition-colors group"
                  >
                    <td className="px-6 py-4 font-mono text-xs text-slate-500">
                      {prob.id}
                    </td>
                    <td className="px-6 py-4">
                      <Link
                        to={`/problems/${prob.slug}`}
                        className="font-semibold text-slate-100 hover:text-indigo-400 transition-colors group-hover:translate-x-0.5 inline-flex items-center gap-1.5"
                      >
                        {prob.title}
                      </Link>
                    </td>
                    <td className="px-6 py-4">
                      <DifficultyBadge difficulty={prob.difficulty} />
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex flex-wrap gap-1.5 max-w-xs">
                        {prob.tags ? (
                          prob.tags.split(',').map((t, idx) => (
                            <span
                              key={idx}
                              className="px-2 py-0.5 rounded text-[11px] bg-slate-800 text-slate-300 border border-slate-700/60"
                            >
                              {t.trim()}
                            </span>
                          ))
                        ) : (
                          <span className="text-slate-600 text-xs">—</span>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <Link to={`/problems/${prob.slug}`}>
                        <Button
                          variant="secondary"
                          size="sm"
                          icon={ArrowRight}
                          className="hover:border-indigo-500/50 hover:text-indigo-300"
                        >
                          View
                        </Button>
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Pagination Controls */}
          {totalPages > 1 && (
            <div className="px-6 py-4 border-t border-slate-800 flex items-center justify-between text-xs text-slate-400">
              <span>
                Page <strong className="text-slate-200">{page + 1}</strong> of{' '}
                <strong className="text-slate-200">{totalPages}</strong>
              </span>
              <div className="flex items-center gap-2">
                <Button
                  variant="secondary"
                  size="sm"
                  disabled={page === 0}
                  onClick={() => setPage((p) => Math.max(0, p - 1))}
                  icon={ChevronLeft}
                >
                  Previous
                </Button>
                <Button
                  variant="secondary"
                  size="sm"
                  disabled={page >= totalPages - 1}
                  onClick={() => setPage((p) => p + 1)}
                  icon={ChevronRight}
                >
                  Next
                </Button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Admin Add Problem Modal */}
      {isAdmin && (
        <AdminProblemModal
          isOpen={isAddModalOpen}
          onClose={() => setIsAddModalOpen(false)}
          onProblemCreated={() => {
            setPage(0);
            fetchProblems();
          }}
        />
      )}
    </div>
  );
}
