import React from 'react';

export default function Card({ children, className = '', title, subtitle, actions, ...props }) {
  return (
    <div
      className={`bg-slate-900/90 border border-slate-800/80 rounded-xl shadow-xl shadow-black/20 backdrop-blur-sm ${className}`}
      {...props}
    >
      {(title || subtitle || actions) && (
        <div className="px-6 py-4 border-b border-slate-800/80 flex items-center justify-between flex-wrap gap-2">
          <div>
            {title && <h3 className="text-base font-semibold text-slate-100">{title}</h3>}
            {subtitle && <p className="text-xs text-slate-400 mt-0.5">{subtitle}</p>}
          </div>
          {actions && <div className="flex items-center gap-2">{actions}</div>}
        </div>
      )}
      <div className="p-6">{children}</div>
    </div>
  );
}
