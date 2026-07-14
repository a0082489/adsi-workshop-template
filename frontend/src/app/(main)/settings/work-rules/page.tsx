'use client';

import { useEffect, useState } from 'react';
import { apiClient, ApiError } from '@/lib/api-client';
import type { CompanyResponse } from '@/types';

export default function WorkRulesPage() {
  const [coreTimeStart, setCoreTimeStart] = useState('');
  const [coreTimeEnd, setCoreTimeEnd] = useState('');
  const [standardHours, setStandardHours] = useState('8.0');
  const [breakHours, setBreakHours] = useState('1.0');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [companyId, setCompanyId] = useState<number | null>(null);

  useEffect(() => {
    const stored = localStorage.getItem('employee');
    if (stored) {
      const emp = JSON.parse(stored);
      setCompanyId(emp.companyId);
    }
  }, []);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!companyId) return;
    setError('');
    setMessage('');
    setLoading(true);

    try {
      await apiClient<CompanyResponse>(`/companies/${companyId}/work-rules`, {
        method: 'PUT',
        body: JSON.stringify({
          coreTimeStart: coreTimeStart || null,
          coreTimeEnd: coreTimeEnd || null,
          standardWorkingHours: parseFloat(standardHours),
          breakHours: parseFloat(breakHours),
        }),
      });
      setMessage('勤務ルールを更新しました');
    } catch (err) {
      if (err instanceof ApiError) setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-gray-800">勤務ルール設定</h2>

      <div className="max-w-md rounded-lg bg-white p-6 shadow">
        <form onSubmit={handleSubmit} className="space-y-4">
          {error && (
            <div className="rounded bg-red-50 p-3 text-sm text-red-600">{error}</div>
          )}
          {message && (
            <div className="rounded bg-green-50 p-3 text-sm text-green-600">{message}</div>
          )}
          <div>
            <label htmlFor="coreStart" className="block text-sm font-medium text-gray-700">
              コアタイム開始
            </label>
            <input
              id="coreStart"
              type="time"
              value={coreTimeStart}
              onChange={(e) => setCoreTimeStart(e.target.value)}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2"
            />
          </div>
          <div>
            <label htmlFor="coreEnd" className="block text-sm font-medium text-gray-700">
              コアタイム終了
            </label>
            <input
              id="coreEnd"
              type="time"
              value={coreTimeEnd}
              onChange={(e) => setCoreTimeEnd(e.target.value)}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2"
            />
          </div>
          <div>
            <label htmlFor="stdHours" className="block text-sm font-medium text-gray-700">
              1日の所定労働時間
            </label>
            <input
              id="stdHours"
              type="number"
              step="0.5"
              min="1"
              max="24"
              value={standardHours}
              onChange={(e) => setStandardHours(e.target.value)}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2"
              required
            />
          </div>
          <div>
            <label htmlFor="breakHrs" className="block text-sm font-medium text-gray-700">
              休憩時間（時間）
            </label>
            <input
              id="breakHrs"
              type="number"
              step="0.5"
              min="0"
              max="4"
              value={breakHours}
              onChange={(e) => setBreakHours(e.target.value)}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2"
              required
            />
          </div>
          <button
            type="submit"
            disabled={loading}
            className="rounded-md bg-blue-600 px-4 py-2 text-white hover:bg-blue-700 disabled:opacity-50"
          >
            {loading ? '保存中...' : '保存'}
          </button>
        </form>
      </div>
    </div>
  );
}
