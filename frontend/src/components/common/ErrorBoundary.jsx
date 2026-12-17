import React from 'react';
import { AlertTriangle, RefreshCw, Home } from 'lucide-react';
import Button from './Button';

export default class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, error: null, errorInfo: null };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, error };
  }

  componentDidCatch(error, errorInfo) {
    this.setState({ errorInfo });
    // Log error to console (or external telemetry in production)
    console.error('ErrorBoundary caught an unhandled rendering error:', error, errorInfo);
  }

  handleReset = () => {
    this.setState({ hasError: false, error: null, errorInfo: null });
    window.location.reload();
  };

  render() {
    if (this.state.hasError) {
      return (
        <div className="min-h-[60vh] flex flex-col items-center justify-center p-6 text-center">
          <div className="max-w-md w-full bg-slate-900 border border-rose-500/30 rounded-2xl p-6 shadow-2xl">
            <div className="w-12 h-12 mx-auto rounded-full bg-rose-500/10 text-rose-400 flex items-center justify-center mb-4">
              <AlertTriangle className="w-6 h-6" />
            </div>

            <h2 className="text-xl font-bold text-white mb-2">Something went wrong</h2>
            <p className="text-sm text-slate-400 mb-6">
              An unexpected error occurred while rendering this interface. You can reload the page or return to the dashboard.
            </p>

            {this.state.error && (
              <div className="mb-6 text-left">
                <details className="bg-slate-950/70 border border-slate-800 rounded-lg p-3 text-xs text-rose-300 font-mono overflow-auto max-h-40">
                  <summary className="cursor-pointer text-slate-400 hover:text-slate-200 mb-1 select-none">
                    Error details
                  </summary>
                  <p className="whitespace-pre-wrap">{this.state.error?.toString()}</p>
                </details>
              </div>
            )}

            <div className="flex items-center justify-center gap-3">
              <Button
                variant="primary"
                onClick={this.handleReset}
                icon={RefreshCw}
              >
                Reload Page
              </Button>
              <a href="/dashboard">
                <Button variant="secondary" icon={Home}>
                  Dashboard
                </Button>
              </a>
            </div>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}
