'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';

const NAV_ITEMS = [
  { href: '/attendance', label: '打刻・勤怠' },
  { href: '/applications', label: '申請' },
  { href: '/leaves', label: '休暇' },
  { href: '/dashboard', label: 'ダッシュボード' },
  { href: '/reports', label: 'レポート' },
  { href: '/settings/work-rules', label: '勤務ルール設定' },
];

export default function Sidebar() {
  const pathname = usePathname();

  return (
    <nav className="w-56 border-r bg-white p-4">
      <ul className="space-y-1">
        {NAV_ITEMS.map((item) => {
          const isActive = pathname?.startsWith(item.href);
          return (
            <li key={item.href}>
              <Link
                href={item.href}
                className={`block rounded px-3 py-2 text-sm ${
                  isActive
                    ? 'bg-blue-50 font-medium text-blue-700'
                    : 'text-gray-700 hover:bg-gray-100'
                }`}
              >
                {item.label}
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
