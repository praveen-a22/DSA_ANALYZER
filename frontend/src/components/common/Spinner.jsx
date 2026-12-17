import React from 'react';

export default function Spinner({ size = 'md', className = '', label = 'Loading...' }) {
  const sizes = {
    sm: 'w-4 h-4 border-2',
    md: 'w-8 h-8 border-3',
    lg: 'w-12 h-12 border-4',
  };

  return (
    <div className={`flex flex-col items-center justify-center p-4 gap-3 ${className}`} role="status">
      <div
        className={`${sizes[size]} rounded-full border-slate-700 border-t-indigo-500 animate-spin`}
      />
      {label && <span className="text-xs font-medium text-slate-400">{label}</span>}
      <span className="sr-only">Loading</span>
    </div>
  );
}
