'use client';

import { useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';
import type { EmployeeInfo } from '@/types';

export default function Header() {
  const router = useRouter();
  const [employee, setEmployee] = useState<EmployeeInfo | null>(null);

  useEffect(() => {
    const stored = localStorage.getItem('employee');
    if (stored) {
      setEmployee(JSON.parse(stored));
    }
  }, []);

  function handleLogout() {
    localStorage.removeItem('token');
    localStorage.removeItem('employee');
    router.push('/login');
  }

  return (
    <header className="flex h-16 items-center justify-between border-b bg-white px-6">
      <h1 className="text-lg font-semibold text-gray-800">勤怠管理システム</h1>
      <div className="flex items-center gap-4">
        {employee && (
          <span className="text-sm text-gray-600">
            {employee.name}（{employee.companyName}）
          </span>
        )}
        <button
          onClick={handleLogout}
          className="rounded bg-gray-200 px-3 py-1 text-sm text-gray-700 hover:bg-gray-300"
        >
          ログアウト
        </button>
      </div>
    </header>
  );
}
