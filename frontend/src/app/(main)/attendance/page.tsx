'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { apiClient, ApiError } from '@/lib/api-client';
import type { AttendanceResponse } from '@/types';

export default function AttendancePage() {
  const [today, setToday] = useState<AttendanceResponse | null>(null);
  const [monthly, setMonthly] = useState<AttendanceResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');

  const now = new Date();
  const yearMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;

  useEffect(() => {
    loadMonthly();
  }, []);

  async function loadMonthly() {
    try {
      const data = await apiClient<AttendanceResponse[]>(`/attendance?yearMonth=${yearMonth}`);
      setMonthly(data);
      const todayStr = now.toISOString().split('T')[0];
      const todayRecord = data.find((a) => a.workDate === todayStr);
      setToday(todayRecord || null);
    } catch {
      // ignore
    }
  }

  async function handleClockIn() {
    setLoading(true);
    setMessage('');
    try {
      const data = await apiClient<AttendanceResponse>('/attendance/clock-in', { method: 'POST' });
      setToday(data);
      setMessage('出勤を記録しました');
      loadMonthly();
    } catch (err) {
      if (err instanceof ApiError) setMessage(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleClockOut() {
    setLoading(true);
    setMessage('');
    try {
      const data = await apiClient<AttendanceResponse>('/attendance/clock-out', { method: 'POST' });
      setToday(data);
      setMessage('退勤を記録しました');
      loadMonthly();
    } catch (err) {
      if (err instanceof ApiError) setMessage(err.message);
    } finally {
      setLoading(false);
    }
  }

  function formatTime(dt: string | null): string {
    if (!dt) return '-';
    return new Date(dt).toLocaleTimeString('ja-JP', { hour: '2-digit', minute: '2-digit' });
  }

  function formatMinutes(min: number | null): string {
    if (min == null) return '-';
    const h = Math.floor(min / 60);
    const m = min % 60;
    return `${h}時間${m > 0 ? m + '分' : ''}`;
  }

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-gray-800">出退勤打刻</h2>

      <div className="rounded-lg bg-white p-6 shadow">
        <div className="mb-4 text-center">
          <p className="text-sm text-gray-500">本日の状態</p>
          {today ? (
            <div className="mt-2 text-sm text-gray-700">
              <p>出勤: {formatTime(today.clockIn)}</p>
              <p>退勤: {formatTime(today.clockOut)}</p>
              {today.workingMinutes != null && (
                <p>実労働: {formatMinutes(today.workingMinutes)}</p>
              )}
            </div>
          ) : (
            <p className="mt-2 text-sm text-gray-500">未打刻</p>
          )}
        </div>

        <div className="flex justify-center gap-4">
          <button
            onClick={handleClockIn}
            disabled={loading || !!today?.clockIn}
            className="rounded-lg bg-blue-600 px-6 py-3 text-white hover:bg-blue-700 disabled:opacity-50"
          >
            出勤
          </button>
          <button
            onClick={handleClockOut}
            disabled={loading || !today?.clockIn || !!today?.clockOut}
            className="rounded-lg bg-green-600 px-6 py-3 text-white hover:bg-green-700 disabled:opacity-50"
          >
            退勤
          </button>
        </div>

        {message && (
          <p className="mt-3 text-center text-sm text-blue-600">{message}</p>
        )}
      </div>

      <div className="rounded-lg bg-white p-6 shadow">
        <h3 className="mb-4 text-lg font-semibold text-gray-700">
          {yearMonth} の勤怠一覧
        </h3>
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b text-left text-gray-500">
              <th className="pb-2">日付</th>
              <th className="pb-2">出勤</th>
              <th className="pb-2">退勤</th>
              <th className="pb-2">実労働時間</th>
              <th className="pb-2">修正</th>
              <th className="pb-2"></th>
            </tr>
          </thead>
          <tbody>
            {monthly.map((a) => (
              <tr key={a.id} className="border-b">
                <td className="py-2">{a.workDate}</td>
                <td className="py-2">{formatTime(a.clockIn)}</td>
                <td className="py-2">{formatTime(a.clockOut)}</td>
                <td className="py-2">{formatMinutes(a.workingMinutes)}</td>
                <td className="py-2">{a.modified ? '修正済' : ''}</td>
                <td className="py-2">
                  <Link
                    href={`/attendance/${a.workDate}`}
                    className="text-blue-600 hover:underline"
                  >
                    修正
                  </Link>
                </td>
              </tr>
            ))}
            {monthly.length === 0 && (
              <tr>
                <td colSpan={6} className="py-4 text-center text-gray-400">
                  打刻データがありません
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
