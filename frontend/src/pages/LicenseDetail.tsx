import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { licenseService } from '../services/api';
import type { License, ComparisonResponse } from '../types';

const LicenseDetail = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { hasRole } = useAuth();
  const canEdit = hasRole('ADMIN') || hasRole('ANALYST');
  const isNew = id === 'new';

  const [license, setLicense] = useState<License | null>(null);
  const [loading, setLoading] = useState(!isNew);
  const [isEditing, setIsEditing] = useState(false);
  const [feePercentage, setFeePercentage] = useState('');
  const [compareId, setCompareId] = useState('');
  const [comparison, setComparison] = useState<ComparisonResponse | null>(null);

  // Form state for creating/editing
  const [formData, setFormData] = useState({
    type: 'CTL',
    companyName: '',
    email: '',
    gpsCoordinates: '',
    issueDate: '',
    validityPeriodYears: 15,
    applicationFee: 800,
    licenseFee: 100000000,
    annualFrequencyFee: 0,
    annualContribution: 3000,
  });

  useEffect(() => {
    if (id && !isNew) {
      fetchLicense();
    }
  }, [id, isNew]);

  const fetchLicense = async () => {
    try {
      const response = await licenseService.getById(Number(id));
      setLicense(response.data);
      setFormData({
        type: response.data.type || 'CTL',
        companyName: response.data.companyName || '',
        email: response.data.email || '',
        gpsCoordinates: response.data.gpsCoordinates || '',
        issueDate: response.data.issueDate || '',
        validityPeriodYears: response.data.validityPeriodYears || 15,
        applicationFee: response.data.applicationFee || 800,
        licenseFee: response.data.licenseFee || 100000000,
        annualFrequencyFee: response.data.annualFrequencyFee || 0,
        annualContribution: response.data.annualContribution || 3000,
      });
    } catch (error) {
      console.error('Error fetching license:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleAdjustFee = async () => {
    if (!feePercentage || !id) return;

    try {
      const response = await licenseService.adjustFee(Number(id), Number(feePercentage));
      setLicense(response.data);
      setFeePercentage('');
      alert('Application fee adjusted successfully');
    } catch (error: any) {
      alert(error.response?.data?.message || 'Error adjusting fee');
    }
  };

  const handleCompare = async () => {
    if (!compareId || !id) return;

    try {
      const response = await licenseService.compare(Number(id), Number(compareId));
      setComparison(response.data);
    } catch (error: any) {
      alert(error.response?.data?.message || 'Error comparing licenses');
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    try {
      if (isNew) {
        await licenseService.create(formData);
        alert('License created successfully');
        navigate('/licenses');
      } else {
        const response = await licenseService.update(Number(id), formData);
        setLicense(response.data);
        setIsEditing(false);
        alert('License updated successfully');
      }
    } catch (error: any) {
      alert(error.response?.data?.message || `Error ${isNew ? 'creating' : 'updating'} license`);
    }
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: name.includes('Fee') || name.includes('Contribution') || name === 'validityPeriodYears'
        ? Number(value)
        : value
    }));
  };

  if (loading) {
    return <div className="text-center py-12">Loading...</div>;
  }

  if (!isNew && !license) {
    return <div className="text-center py-12">License not found</div>;
  }

  // Show form for creating or editing
  if (isNew || isEditing) {
    return (
      <div className="px-4 py-6 sm:px-0">
        <div className="mb-4">
          <button
            onClick={() => navigate('/licenses')}
            className="text-indigo-600 hover:text-indigo-900"
          >
            ← Back to Licenses
          </button>
        </div>

        <div className="bg-white shadow sm:rounded-lg">
          <div className="px-4 py-5 sm:px-6">
            <h3 className="text-lg leading-6 font-medium text-gray-900">
              {isNew ? 'Create New License' : 'Edit License'}
            </h3>
          </div>

          <form onSubmit={handleSubmit} className="border-t border-gray-200">
            <div className="px-4 py-5 sm:p-6 space-y-6">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  License Type
                </label>
                <select
                  name="type"
                  value={formData.type}
                  onChange={handleInputChange}
                  required
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                >
                  <option value="CTL">CTL - Cellular Telecommunications License</option>
                  <option value="PRSL">PRSL - Public Radio Station License</option>
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Company Name
                </label>
                <input
                  type="text"
                  name="companyName"
                  value={formData.companyName}
                  onChange={handleInputChange}
                  required
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Email
                </label>
                <input
                  type="email"
                  name="email"
                  value={formData.email}
                  onChange={handleInputChange}
                  required
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  GPS Coordinates (latitude,longitude)
                </label>
                <input
                  type="text"
                  name="gpsCoordinates"
                  value={formData.gpsCoordinates}
                  onChange={handleInputChange}
                  required
                  placeholder="e.g., 40.7128,-74.0060"
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Issue Date
                </label>
                <input
                  type="date"
                  name="issueDate"
                  value={formData.issueDate}
                  onChange={handleInputChange}
                  required
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Validity Period (years)
                </label>
                <input
                  type="number"
                  name="validityPeriodYears"
                  value={formData.validityPeriodYears}
                  onChange={handleInputChange}
                  required
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Application Fee ($)
                </label>
                <input
                  type="number"
                  name="applicationFee"
                  value={formData.applicationFee}
                  onChange={handleInputChange}
                  required
                  step="0.01"
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  License Fee ($)
                </label>
                <input
                  type="number"
                  name="licenseFee"
                  value={formData.licenseFee}
                  onChange={handleInputChange}
                  required
                  step="0.01"
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Annual Frequency Fee ($)
                </label>
                <input
                  type="number"
                  name="annualFrequencyFee"
                  value={formData.annualFrequencyFee}
                  onChange={handleInputChange}
                  required
                  step="0.01"
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Annual USF Contribution ($)
                </label>
                <input
                  type="number"
                  name="annualContribution"
                  value={formData.annualContribution}
                  onChange={handleInputChange}
                  required
                  step="0.01"
                  className="block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                />
              </div>

              <div className="flex justify-end gap-3">
                <button
                  type="button"
                  onClick={() => isNew ? navigate('/licenses') : setIsEditing(false)}
                  className="px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-indigo-600 hover:bg-indigo-700"
                >
                  {isNew ? 'Create License' : 'Update License'}
                </button>
              </div>
            </div>
          </form>
        </div>
      </div>
    );
  }

  // Show details view for viewing only
  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="mb-4 flex justify-between items-center">
        <button
          onClick={() => navigate('/licenses')}
          className="text-indigo-600 hover:text-indigo-900"
        >
          ← Back to Licenses
        </button>
        {canEdit && (
          <button
            onClick={() => setIsEditing(true)}
            className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700"
          >
            Edit License
          </button>
        )}
      </div>

      <div className="bg-white shadow overflow-hidden sm:rounded-lg mb-6">
        <div className="px-4 py-5 sm:px-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900">
            License Details - {license?.type}
          </h3>
          <p className="mt-1 max-w-2xl text-sm text-gray-500">
            Company: {license?.companyName}
          </p>
        </div>
        <div className="border-t border-gray-200">
          <dl>
            <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">License ID</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">{license?.id}</dd>
            </div>
            <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">License Type</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">
                <span className={`inline-flex rounded-full px-2 text-xs font-semibold leading-5 ${
                  license?.type === 'CTL' ? 'bg-blue-100 text-blue-800' : 'bg-green-100 text-green-800'
                }`}>
                  {license?.type}
                </span>
              </dd>
            </div>
            <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Company Name</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">{license?.companyName}</dd>
            </div>
            <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Email</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">{license?.email}</dd>
            </div>
            <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">GPS Coordinates</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">{license?.gpsCoordinates}</dd>
            </div>
            <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Issue Date</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">{license?.issueDate}</dd>
            </div>
            <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Validity Period</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">{license?.validityPeriodYears} years</dd>
            </div>
            <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Years Before Expiry</dt>
              <dd className="mt-1 text-sm font-semibold sm:mt-0 sm:col-span-2">
                <span className={(license?.yearsBeforeExpiry || 0) <= 1 ? 'text-red-600' : 'text-gray-900'}>
                  {license?.yearsBeforeExpiry} years
                </span>
              </dd>
            </div>
            <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Application Fee</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">${license?.applicationFee}</dd>
            </div>
            <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">License Fee</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">${license?.licenseFee}</dd>
            </div>
            <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Annual Frequency Fee</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">${license?.annualFrequencyFee}</dd>
            </div>
            <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Annual USF Contribution</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">${license?.annualContribution}</dd>
            </div>
          </dl>
        </div>
      </div>

      {canEdit && (
        <div className="bg-white shadow sm:rounded-lg mb-6">
          <div className="px-4 py-5 sm:p-6">
            <h3 className="text-lg leading-6 font-medium text-gray-900 mb-4">
              Adjust Application Fee
            </h3>
            <div className="flex items-center gap-4">
              <input
                type="number"
                value={feePercentage}
                onChange={(e) => setFeePercentage(e.target.value)}
                placeholder="Percentage (e.g., 10 for +10%, -5 for -5%)"
                className="flex-1 rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
              />
              <button
                onClick={handleAdjustFee}
                className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700"
              >
                Adjust Fee
              </button>
            </div>
          </div>
        </div>
      )}

      <div className="bg-white shadow sm:rounded-lg">
        <div className="px-4 py-5 sm:p-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900 mb-4">
            Compare with Another License
          </h3>
          <div className="flex items-center gap-4 mb-4">
            <input
              type="number"
              value={compareId}
              onChange={(e) => setCompareId(e.target.value)}
              placeholder="Enter License ID to compare"
              className="flex-1 rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
            />
            <button
              onClick={handleCompare}
              className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700"
            >
              Compare
            </button>
          </div>

          {comparison && (
            <div className="mt-4">
              <p className="font-semibold mb-2">
                Licenses are {comparison.equal ? 'EQUAL' : 'DIFFERENT'}
              </p>
              {!comparison.equal && Object.keys(comparison.differences).length > 0 && (
                <div className="bg-gray-50 p-4 rounded-md">
                  <h4 className="font-semibold mb-2">Differences:</h4>
                  <ul className="space-y-1">
                    {Object.entries(comparison.differences).map(([field, [a, b]]) => (
                      <li key={field} className="text-sm">
                        <strong>{field}:</strong> {JSON.stringify(a)} vs {JSON.stringify(b)}
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default LicenseDetail;
