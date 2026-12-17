import React, { useState } from 'react';
import Modal from '../common/Modal';
import Input from '../common/Input';
import Button from '../common/Button';
import Alert from '../common/Alert';
import { problemApi } from '../../api/problemApi';
import { Plus, Trash2, CheckCircle2, Shield } from 'lucide-react';

export default function AdminProblemModal({ isOpen, onClose, onProblemCreated }) {
  const [formData, setFormData] = useState({
    title: '',
    slug: '',
    difficulty: 'EASY',
    tags: '',
    constraints: '',
    description: '',
    timeLimitMs: 2000,
    memoryLimitKb: 262144,
  });

  const [testCases, setTestCases] = useState([
    { input: '', expectedOutput: '', isSample: true, isHidden: false },
    { input: '', expectedOutput: '', isSample: false, isHidden: true },
  ]);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleTitleChange = (e) => {
    const title = e.target.value;
    const generatedSlug = title
      .toLowerCase()
      .trim()
      .replace(/[^a-z0-9\s-]/g, '')
      .replace(/\s+/g, '-');
    setFormData((prev) => ({ ...prev, title, slug: generatedSlug }));
  };

  const handleTestCaseChange = (index, field, value) => {
    setTestCases((prev) => {
      const updated = [...prev];
      updated[index] = { ...updated[index], [field]: value };
      return updated;
    });
  };

  const addTestCaseRow = () => {
    setTestCases((prev) => [
      ...prev,
      { input: '', expectedOutput: '', isSample: false, isHidden: true },
    ]);
  };

  const removeTestCaseRow = (index) => {
    if (testCases.length <= 1) return;
    setTestCases((prev) => prev.filter((_, i) => i !== index));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (!formData.title.trim() || !formData.slug.trim() || !formData.description.trim()) {
      setError('Title, slug, and description are required.');
      return;
    }

    // Validate test cases
    for (let i = 0; i < testCases.length; i++) {
      if (!testCases[i].input.trim() || !testCases[i].expectedOutput.trim()) {
        setError(`Test case #${i + 1} must have both input and expected output.`);
        return;
      }
    }

    setLoading(true);
    try {
      const payload = {
        ...formData,
        timeLimitMs: Number(formData.timeLimitMs),
        memoryLimitKb: Number(formData.memoryLimitKb),
        testCases: testCases.map((tc, idx) => ({
          input: tc.input.trim(),
          expectedOutput: tc.expectedOutput.trim(),
          isSample: tc.isSample,
          isHidden: tc.isHidden,
          orderIndex: idx + 1,
        })),
      };

      const response = await problemApi.createProblem(payload);
      if (response && response.success) {
        onProblemCreated(response.data);
        onClose();
      }
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Failed to create problem');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Add New Problem (Admin)" maxWidth="max-w-3xl">
      {error && <Alert variant="error" className="mb-4">{error}</Alert>}

      <form onSubmit={handleSubmit} className="space-y-4">
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <Input
            label="Problem Title"
            value={formData.title}
            onChange={handleTitleChange}
            placeholder="e.g. Invert Binary Tree"
            required
          />
          <Input
            label="URL Slug"
            value={formData.slug}
            onChange={(e) => setFormData({ ...formData, slug: e.target.value })}
            placeholder="e.g. invert-binary-tree"
            required
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-slate-300 mb-1.5">
              Difficulty
            </label>
            <select
              value={formData.difficulty}
              onChange={(e) => setFormData({ ...formData, difficulty: e.target.value })}
              className="w-full rounded-lg bg-slate-950/60 border border-slate-800 text-slate-100 px-3.5 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
            >
              <option value="EASY">Easy</option>
              <option value="MEDIUM">Medium</option>
              <option value="HARD">Hard</option>
            </select>
          </div>
          <div className="sm:col-span-2">
            <Input
              label="Tags (comma-separated)"
              value={formData.tags}
              onChange={(e) => setFormData({ ...formData, tags: e.target.value })}
              placeholder="e.g. Tree, Depth-First Search, Binary Tree"
            />
          </div>
        </div>

        <div>
          <label className="block text-xs font-semibold uppercase tracking-wider text-slate-300 mb-1.5">
            Problem Description (Markdown) *
          </label>
          <textarea
            rows={4}
            value={formData.description}
            onChange={(e) => setFormData({ ...formData, description: e.target.value })}
            placeholder="Describe the problem, input format, output format, and examples..."
            required
            className="w-full rounded-lg bg-slate-950/60 border border-slate-800 text-slate-100 p-3 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500/20"
          />
        </div>

        <div>
          <Input
            label="Constraints"
            value={formData.constraints}
            onChange={(e) => setFormData({ ...formData, constraints: e.target.value })}
            placeholder="e.g. 1 <= n <= 10^5, -10^4 <= nums[i] <= 10^4"
          />
        </div>

        <div className="grid grid-cols-2 gap-4">
          <Input
            label="Time Limit (ms)"
            type="number"
            value={formData.timeLimitMs}
            onChange={(e) => setFormData({ ...formData, timeLimitMs: e.target.value })}
          />
          <Input
            label="Memory Limit (KB)"
            type="number"
            value={formData.memoryLimitKb}
            onChange={(e) => setFormData({ ...formData, memoryLimitKb: e.target.value })}
          />
        </div>

        {/* Dynamic Test Cases Section */}
        <div className="pt-4 border-t border-slate-800 space-y-3">
          <div className="flex items-center justify-between">
            <h4 className="text-xs font-bold uppercase tracking-wider text-slate-300">
              Test Cases ({testCases.length})
            </h4>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={addTestCaseRow}
              icon={Plus}
            >
              Add Test Case
            </Button>
          </div>

          <div className="space-y-3 max-h-60 overflow-y-auto pr-1">
            {testCases.map((tc, index) => (
              <div
                key={index}
                className="p-3 rounded-lg bg-slate-950/60 border border-slate-800/80 space-y-2 text-xs"
              >
                <div className="flex items-center justify-between text-slate-400 font-semibold">
                  <span>Case #{index + 1}</span>
                  <div className="flex items-center gap-3">
                    <label className="flex items-center gap-1.5 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={tc.isSample}
                        onChange={(e) =>
                          handleTestCaseChange(index, 'isSample', e.target.checked)
                        }
                        className="rounded border-slate-700 text-indigo-600 focus:ring-indigo-500"
                      />
                      Sample
                    </label>
                    <label className="flex items-center gap-1.5 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={tc.isHidden}
                        onChange={(e) =>
                          handleTestCaseChange(index, 'isHidden', e.target.checked)
                        }
                        className="rounded border-slate-700 text-indigo-600 focus:ring-indigo-500"
                      />
                      Hidden
                    </label>
                    {testCases.length > 1 && (
                      <button
                        type="button"
                        onClick={() => removeTestCaseRow(index)}
                        className="text-slate-500 hover:text-rose-400 p-1"
                        title="Remove"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    )}
                  </div>
                </div>

                <div className="grid grid-cols-2 gap-2">
                  <textarea
                    rows={2}
                    value={tc.input}
                    onChange={(e) => handleTestCaseChange(index, 'input', e.target.value)}
                    placeholder="Input (e.g. 4 9\n2 7 11 15)"
                    className="w-full rounded bg-slate-900 border border-slate-800 text-slate-100 p-2 font-mono text-[11px]"
                  />
                  <textarea
                    rows={2}
                    value={tc.expectedOutput}
                    onChange={(e) => handleTestCaseChange(index, 'expectedOutput', e.target.value)}
                    placeholder="Expected Output (e.g. 0 1)"
                    className="w-full rounded bg-slate-900 border border-slate-800 text-slate-100 p-2 font-mono text-[11px]"
                  />
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="pt-4 border-t border-slate-800 flex items-center justify-end gap-3">
          <Button variant="ghost" onClick={onClose} disabled={loading}>
            Cancel
          </Button>
          <Button type="submit" variant="primary" loading={loading} icon={CheckCircle2}>
            Save Problem
          </Button>
        </div>
      </form>
    </Modal>
  );
}
