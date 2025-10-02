import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { licenseService } from '../services/api';
import type { License, DashboardStats } from '../types';

const Dashboard = () => {
  const [stats, setStats] = useState<DashboardStats>({
    totalLicenses: 0,
    expiringSoon: 0,
    ctlCount: 0,
    prslCount: 0
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const [allResponse, expiringSoonResponse, ctlResponse, prslResponse] = await Promise.all([
          licenseService.getAll(),
          licenseService.getAll({ expiringSoon: true }),
          licenseService.getAll({ type: 'CTL' }),
          licenseService.getAll({ type: 'PRSL' })
        ]);

        setStats({
          totalLicenses: allResponse.data.length,
          expiringSoon: expiringSoonResponse.data.length,
          ctlCount: ctlResponse.data.length,
          prslCount: prslResponse.data.length
        });
      } catch (error) {
        console.error('Error fetching stats:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchStats();
  }, []);

  if (loading) {
    return <div className="text-center py-12">Loading...</div>;
  }

  return (
    <div className="px-4 py-6 sm:px-0">
      <h1 className="text-3xl font-bold text-gray-900 mb-8">Dashboard</h1>

      <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-4 mb-8">
        <div className="bg-white overflow-hidden shadow rounded-lg">
          <div className="px-4 py-5 sm:p-6">
            <dt className="text-sm font-medium text-gray-500 truncate">Total Licenses</dt>
            <dd className="mt-1 text-3xl font-semibold text-gray-900">{stats.totalLicenses}</dd>
          </div>
        </div>

        <div className="bg-white overflow-hidden shadow rounded-lg">
          <div className="px-4 py-5 sm:p-6">
            <dt className="text-sm font-medium text-gray-500 truncate">Expiring Soon</dt>
            <dd className="mt-1 text-3xl font-semibold text-orange-600">{stats.expiringSoon}</dd>
          </div>
        </div>

        <div className="bg-white overflow-hidden shadow rounded-lg">
          <div className="px-4 py-5 sm:p-6">
            <dt className="text-sm font-medium text-gray-500 truncate">CTL Licenses</dt>
            <dd className="mt-1 text-3xl font-semibold text-blue-600">{stats.ctlCount}</dd>
          </div>
        </div>

        <div className="bg-white overflow-hidden shadow rounded-lg">
          <div className="px-4 py-5 sm:p-6">
            <dt className="text-sm font-medium text-gray-500 truncate">PRSL Licenses</dt>
            <dd className="mt-1 text-3xl font-semibold text-green-600">{stats.prslCount}</dd>
          </div>
        </div>
      </div>

      <div className="bg-white shadow rounded-lg p-6 mb-8">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">Quick Actions</h2>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <Link
            to="/licenses"
            className="inline-flex items-center justify-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700"
          >
            View All Licenses
          </Link>
          <Link
            to="/licenses?expiringSoon=true"
            className="inline-flex items-center justify-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-orange-600 hover:bg-orange-700"
          >
            View Expiring Licenses
          </Link>
          <Link
            to="/map"
            className="inline-flex items-center justify-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-green-600 hover:bg-green-700"
          >
            View Map
          </Link>
        </div>
      </div>

      <div className="bg-white shadow rounded-lg p-6">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">System Information</h2>
        <dl className="grid grid-cols-1 gap-x-4 gap-y-6 sm:grid-cols-2">
          <div>
            <dt className="text-sm font-medium text-gray-500">CTL Defaults</dt>
            <dd className="mt-1 text-sm text-gray-900">
              <ul className="list-disc list-inside">
                <li>Application Fee: $800</li>
                <li>License Fee: $100,000,000</li>
                <li>Validity: 15 years</li>
                <li>Annual USF Contribution: $3,000</li>
              </ul>
            </dd>
          </div>
          <div>
            <dt className="text-sm font-medium text-gray-500">PRSL Defaults</dt>
            <dd className="mt-1 text-sm text-gray-900">
              <ul className="list-disc list-inside">
                <li>Application Fee: $350</li>
                <li>License Fee: $2,000,000</li>
                <li>Validity: Variable</li>
                <li>Annual Frequency Fee: $2,000</li>
              </ul>
            </dd>
          </div>
        </dl>
      </div>
    </div>
  );
};

export default Dashboard;
