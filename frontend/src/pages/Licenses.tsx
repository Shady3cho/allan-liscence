import { useState, useEffect } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { licenseService } from '../services/api';
import type { License } from '../types';
import { PlusIcon, PencilIcon, TrashIcon } from '@heroicons/react/24/outline';

const Licenses = () => {
  const [licenses, setLicenses] = useState<License[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchParams] = useSearchParams();
  const { hasRole } = useAuth();
  const canEdit = hasRole('ADMIN') || hasRole('ANALYST');

  useEffect(() => {
    fetchLicenses();
  }, [searchParams]);

  const fetchLicenses = async () => {
    try {
      const type = searchParams.get('type') || undefined;
      const companyName = searchParams.get('companyName') || undefined;
      const expiringSoon = searchParams.get('expiringSoon') === 'true' || undefined;

      const response = await licenseService.getAll({ type, companyName, expiringSoon });
      setLicenses(response.data);
    } catch (error) {
      console.error('Error fetching licenses:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Are you sure you want to delete this license?')) return;

    try {
      await licenseService.delete(id);
      fetchLicenses();
    } catch (error: any) {
      alert(error.response?.data?.message || 'Error deleting license');
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading...</div>;
  }

  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="sm:flex sm:items-center">
        <div className="sm:flex-auto">
          <h1 className="text-3xl font-bold text-gray-900">Licenses</h1>
          <p className="mt-2 text-sm text-gray-700">
            A list of all licenses including their company, type, and expiry information.
          </p>
        </div>
        {canEdit && (
          <div className="mt-4 sm:mt-0 sm:ml-16 sm:flex-none">
            <Link
              to="/licenses/new"
              className="inline-flex items-center justify-center rounded-md border border-transparent bg-indigo-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-indigo-700"
            >
              <PlusIcon className="h-5 w-5 mr-2" />
              Add License
            </Link>
          </div>
        )}
      </div>

      <div className="mt-8 flex flex-col">
        <div className="-my-2 -mx-4 overflow-x-auto sm:-mx-6 lg:-mx-8">
          <div className="inline-block min-w-full py-2 align-middle md:px-6 lg:px-8">
            <div className="overflow-hidden shadow ring-1 ring-black ring-opacity-5 md:rounded-lg">
              <table className="min-w-full divide-y divide-gray-300">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900">ID</th>
                    <th className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900">Type</th>
                    <th className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900">Company</th>
                    <th className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900">Issue Date</th>
                    <th className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900">Validity</th>
                    <th className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900">Years to Expiry</th>
                    <th className="relative py-3.5 pl-3 pr-4 sm:pr-6">
                      <span className="sr-only">Actions</span>
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200 bg-white">
                  {licenses.map((license) => (
                    <tr key={license.id}>
                      <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-500">{license.id}</td>
                      <td className="whitespace-nowrap px-3 py-4 text-sm">
                        <span className={`inline-flex rounded-full px-2 text-xs font-semibold leading-5 ${
                          license.type === 'CTL' ? 'bg-blue-100 text-blue-800' : 'bg-green-100 text-green-800'
                        }`}>
                          {license.type}
                        </span>
                      </td>
                      <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-900">{license.companyName}</td>
                      <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-500">{license.issueDate}</td>
                      <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-500">{license.validityPeriodYears} years</td>
                      <td className="whitespace-nowrap px-3 py-4 text-sm">
                        <span className={`font-semibold ${
                          (license.yearsBeforeExpiry || 0) <= 1 ? 'text-red-600' : 'text-gray-900'
                        }`}>
                          {license.yearsBeforeExpiry} years
                        </span>
                      </td>
                      <td className="relative whitespace-nowrap py-4 pl-3 pr-4 text-right text-sm font-medium sm:pr-6">
                        <Link
                          to={`/licenses/${license.id}`}
                          className="text-indigo-600 hover:text-indigo-900 mr-4"
                        >
                          View
                        </Link>
                        {canEdit && (
                          <button
                            onClick={() => handleDelete(license.id!)}
                            className="text-red-600 hover:text-red-900"
                          >
                            Delete
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Licenses;
