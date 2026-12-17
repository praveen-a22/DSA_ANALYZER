import React, { useState } from 'react';
import Editor from '@monaco-editor/react';
import { Play, RotateCcw, Sun, Moon, Keyboard } from 'lucide-react';
import Button from '../common/Button';

export default function CodeEditor({
  code,
  onChange,
  language = 'CPP',
  onLanguageChange,
  onReset,
  onSubmit,
  loading = false,
  height = '480px',
}) {
  const [theme, setTheme] = useState('vs-dark');

  const monacoLanguage = language === 'CPP' ? 'cpp' : language === 'JAVA' ? 'java' : 'python';

  const toggleTheme = () => {
    setTheme((prev) => (prev === 'vs-dark' ? 'light' : 'vs-dark'));
  };

  const handleEditorDidMount = (editor, monaco) => {
    // Add Ctrl+Enter or Cmd+Enter keybinding for submit
    editor.addCommand(monaco.KeyMod.CtrlCmd | monaco.KeyCode.Enter, () => {
      if (!loading && onSubmit) {
        onSubmit();
      }
    });
  };

  return (
    <div className="flex flex-col h-full bg-slate-900 rounded-xl border border-slate-800 overflow-hidden shadow-xl">
      {/* Editor Header Bar */}
      <div className="flex items-center justify-between px-4 py-2.5 bg-slate-950/80 border-b border-slate-800 text-xs flex-wrap gap-2">
        <div className="flex items-center gap-3">
          {/* Language Selector */}
          <div className="flex items-center gap-1.5">
            <span className="text-slate-400 font-semibold">Language:</span>
            <select
              value={language}
              onChange={(e) => onLanguageChange && onLanguageChange(e.target.value)}
              className="bg-slate-900 border border-slate-700 text-slate-200 rounded px-2 py-1 text-xs focus:ring-1 focus:ring-indigo-500 focus:outline-none"
            >
              <option value="CPP">C++ (GCC 14 / C++20)</option>
              <option value="JAVA">Java (OpenJDK 21)</option>
              <option value="PYTHON">Python 3.12</option>
            </select>
          </div>

          {/* Reset Code */}
          <button
            type="button"
            onClick={onReset}
            title="Reset code to starter template"
            className="flex items-center gap-1 text-slate-400 hover:text-slate-200 transition-colors px-2 py-1 rounded hover:bg-slate-800/80"
          >
            <RotateCcw className="w-3.5 h-3.5" />
            <span>Reset</span>
          </button>
        </div>

        <div className="flex items-center gap-3">
          {/* Theme Toggle */}
          <button
            type="button"
            onClick={toggleTheme}
            className="flex items-center gap-1 text-slate-400 hover:text-slate-200 transition-colors px-2 py-1 rounded hover:bg-slate-800/80"
            title={`Switch to ${theme === 'vs-dark' ? 'Light' : 'Dark'} theme`}
          >
            {theme === 'vs-dark' ? (
              <>
                <Sun className="w-3.5 h-3.5 text-amber-400" />
                <span>Light</span>
              </>
            ) : (
              <>
                <Moon className="w-3.5 h-3.5 text-indigo-400" />
                <span>Dark</span>
              </>
            )}
          </button>

          {/* Keyboard shortcut hint */}
          <span className="hidden sm:inline-flex items-center gap-1 text-[11px] text-slate-500">
            <Keyboard className="w-3 h-3" />
            <kbd className="px-1 py-0.5 rounded bg-slate-800 text-slate-400 border border-slate-700 text-[10px]">
              Ctrl
            </kbd>{' '}
            +{' '}
            <kbd className="px-1 py-0.5 rounded bg-slate-800 text-slate-400 border border-slate-700 text-[10px]">
              Enter
            </kbd>
          </span>

          {/* Submit / Run Button */}
          <Button
            variant="primary"
            size="sm"
            onClick={onSubmit}
            loading={loading}
            icon={Play}
            className="shadow-md shadow-indigo-600/30"
          >
            {loading ? 'Evaluating...' : 'Submit Code'}
          </Button>
        </div>
      </div>

      {/* Monaco Editor Mount */}
      <div className="flex-1 min-h-[350px]">
        <Editor
          height={height}
          language={monacoLanguage}
          theme={theme}
          value={code}
          onChange={(val) => onChange && onChange(val || '')}
          onMount={handleEditorDidMount}
          options={{
            fontSize: 13,
            fontFamily: "'JetBrains Mono', 'Fira Code', Menlo, Monaco, Consolas, monospace",
            minimap: { enabled: false },
            scrollBeyondLastLine: false,
            automaticLayout: true,
            tabSize: 4,
            insertSpaces: true,
            wordWrap: 'on',
            lineNumbers: 'on',
            padding: { top: 12, bottom: 12 },
          }}
        />
      </div>
    </div>
  );
}
