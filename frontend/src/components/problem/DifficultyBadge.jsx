import React from 'react';

export default function DifficultyBadge({ difficulty, size = 'sm' }) {
  const diff = (difficulty || 'EASY').toUpperCase();

  const styles = {
    EASY: 'bg-emerald-500/15 text-emerald-400 border-emerald-500/30',
    MEDIUM: 'bg-amber-500/15 text-amber-400 border-amber-500/30',
    HARD: 'bg-rose-500/15 text-rose-400 border-rose-500/30',
  }[diff] || 'bg-slate-700/20 text-slate-300 border-slate-600/30';

  const sizes = {
    xs: 'px-2 py-0.5 text-[10px]',
    sm: 'px-2.5 py-1 text-xs',
    md: 'px-3 py-1.5 text-sm',
  }[size] || 'px-2.5 py-1 text-xs';

  return (
    <span
      className={`inline-flex items-center font-semibold rounded-full border tracking-wide uppercase ${styles} ${sizes}`}
    >
      {diff}
    </span>
  );
}
