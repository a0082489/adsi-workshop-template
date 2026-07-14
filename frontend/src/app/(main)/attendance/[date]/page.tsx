'use client';

import { useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { apiClient, ApiError } from '@/lib/api-client';
import type { AttendanceResponse } from '@/types';

export default function AttendanceModifyPage() {
  const params = useParams();
  const router = useRouter();
  const date = params.date as string;

  const [clockIn, setClockIn] = useState('');
  const [clockOut, setClockOut] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadAttendance();
  }, [date]);

  async function loadAttendance() {
    try {
      const data = await apiClient<AttendanceResponse>(`/attendance/${date}`);
      if (data.clockIn) {
        setClockIn(data.clockIn.substring(0, 16));
      }
      if (data.clockOut) {
        setClockOut(data.clockOut.substring(0, 16));
      }
    } catch {
      // no record for this date
    }
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await apiClient(`/attendance/${date}`, {
        method: 'PUT',
        body: JSON.stringify({
          clockIn: clockIn ? `${clockIn}:00` : null,
          clockOut: clockOut ? `${clockOut}:00` : null,
        }),
      });
      router.push('/attendance');
    } catch (err) {
      if (err instanceof ApiError) setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-gray-800">打刻修正 — {date}</h2>

      <div className="max-w-md rounded-lg bg-white p-6 shadow">
        <form onSubmit={handleSubmit} className="space-y-4">
          {error && (
            <div className="rounded bg-red-50 p-3 text-sm text-red-600">{error}</div>
          )}
          <div>
            <label htmlFor="clockIn" className="block text-sm font-medium text-gray-700">
              出勤時刻
            </label>
            <input
              id="clockIn"
              type="datetime-local"
              value={clockIn}
              onChange={(e) => setClockIn(e.target.value)}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2"
              required
            />
          </div>
          <div>
            <label htmlFor="clockOut" className="block text-sm font-medium text-gray-700">
              退勤時刻
            </label>
            <input
              id="clockOut"
              type="datetime-local"
              value={clockOut}
              onChange={(e) => setClockOut(e.target.value)}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2"
            />
          </div>
          <div className="flex gap-3">
            <button
              type="submit"
              disabled={loading}
              className="rounded-md bg-blue-600 px-4 py-2 text-white hover:bg-blue-700 disabled:opacity-50"
            >
              {loading ? '保存中...' : '保存'}
            </button>
            <button
              type="button"
              onClick={() => router.push('/attendance')}
              className="rounded-md bg-gray-200 px-4 py-2 text-gray-700 hover:bg-gray-300"
            >
              キャンセル
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
