import { useState } from 'react';
import { reportService } from '../services/api';
import { DocumentArrowDownIcon } from '@heroicons/react/24/outline';

const Reports = () => {
  const [downloading, setDownloading] = useState<string | null>(null);

  const handleDownload = async (format: 'pdf' | 'docx' | 'csv' | 'xlsx') => {
    setDownloading(format);
    try {
      await reportService.download(format);
    } catch (error) {
      console.error('Error downloading report:', error);
      alert('Error downloading report');
    } finally {
      setDownloading(null);
    }
  };

  const reportFormats = [
    {
      format: 'pdf' as const,
      name: 'PDF Report',
      description: 'Portable Document Format - ideal for printing and sharing',
      icon: '📄',
    },
    {
      format: 'docx' as const,
      name: 'Word Document',
      description: 'Microsoft Word format - editable document',
      icon: '📝',
    },
    {
      format: 'csv' as const,
      name: 'CSV File',
      description: 'Comma-separated values - import into spreadsheets',
      icon: '📊',
    },
    {
      format: 'xlsx' as const,
      name: 'Excel Spreadsheet',
      description: 'Microsoft Excel format - advanced data analysis',
      icon: '📈',
    },
  ];

  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="sm:flex sm:items-center">
        <div className="sm:flex-auto">
          <h1 className="text-3xl font-bold text-gray-900">Reports</h1>
          <p className="mt-2 text-sm text-gray-700">
            Download license data in various formats for analysis and record-keeping.
          </p>
        </div>
      </div>

      <div className="mt-8 grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
        {reportFormats.map((report) => (
          <div
            key={report.format}
            className="bg-white overflow-hidden shadow rounded-lg hover:shadow-lg transition-shadow"
          >
            <div className="p-6">
              <div className="flex items-center">
                <div className="flex-shrink-0">
                  <span className="text-4xl">{report.icon}</span>
                </div>
                <div className="ml-5 w-0 flex-1">
                  <dl>
                    <dt className="text-sm font-medium text-gray-500 truncate">
                      {report.name}
                    </dt>
                    <dd className="mt-1 text-xs text-gray-500">
                      {report.description}
                    </dd>
                  </dl>
                </div>
              </div>
              <div className="mt-5">
                <button
                  onClick={() => handleDownload(report.format)}
                  disabled={downloading === report.format}
                  className="w-full inline-flex items-center justify-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  <DocumentArrowDownIcon className="h-5 w-5 mr-2" />
                  {downloading === report.format ? 'Downloading...' : 'Download'}
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>

      <div className="mt-8 bg-blue-50 border-l-4 border-blue-400 p-4">
        <div className="flex">
          <div className="flex-shrink-0">
            <svg
              className="h-5 w-5 text-blue-400"
              xmlns="http://www.w3.org/2000/svg"
              viewBox="0 0 20 20"
              fill="currentColor"
            >
              <path
                fillRule="evenodd"
                d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z"
                clipRule="evenodd"
              />
            </svg>
          </div>
          <div className="ml-3">
            <p className="text-sm text-blue-700">
              <strong>Report Contents:</strong> All reports include license ID, company name, type,
              issue date, GPS coordinates, email, fees, validity period, and years to expiry.
            </p>
          </div>
        </div>
      </div>

      <div className="mt-6 bg-white shadow rounded-lg p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4">Report Information</h2>
        <div className="space-y-3">
          <div>
            <h3 className="text-sm font-medium text-gray-700">PDF Reports</h3>
            <p className="text-sm text-gray-500">
              Professional formatted documents with tables. Best for presentations and archiving.
            </p>
          </div>
          <div>
            <h3 className="text-sm font-medium text-gray-700">Word Documents</h3>
            <p className="text-sm text-gray-500">
              Editable documents that can be customized. Includes formatted tables.
            </p>
          </div>
          <div>
            <h3 className="text-sm font-medium text-gray-700">CSV Files</h3>
            <p className="text-sm text-gray-500">
              Plain text format compatible with all spreadsheet applications. Easy data import.
            </p>
          </div>
          <div>
            <h3 className="text-sm font-medium text-gray-700">Excel Spreadsheets</h3>
            <p className="text-sm text-gray-500">
              Native Excel format with auto-sized columns. Ready for advanced analysis and charts.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Reports;
