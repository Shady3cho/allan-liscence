import { useState, useEffect } from 'react';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';
import { useNavigate } from 'react-router-dom';
import { companyService } from '../services/api';
import type { CompanyLocation } from '../types';
import 'leaflet/dist/leaflet.css';
import L from 'leaflet';

// Fix for default marker icons in React Leaflet
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';

const DefaultIcon = L.icon({
  iconUrl: icon,
  shadowUrl: iconShadow,
  iconSize: [25, 41],
  iconAnchor: [12, 41],
});

L.Marker.prototype.options.icon = DefaultIcon;

const MapView = () => {
  const [locations, setLocations] = useState<CompanyLocation[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    fetchLocations();
  }, []);

  const fetchLocations = async () => {
    try {
      const response = await companyService.getLocations();
      setLocations(response.data);
    } catch (error) {
      console.error('Error fetching locations:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading map...</div>;
  }

  const center: [number, number] = locations.length > 0
    ? [locations[0].latitude, locations[0].longitude]
    : [0, 0];

  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="sm:flex sm:items-center mb-6">
        <div className="sm:flex-auto">
          <h1 className="text-3xl font-bold text-gray-900">Company Locations Map</h1>
          <p className="mt-2 text-sm text-gray-700">
            Geographic distribution of licensed companies
          </p>
        </div>
      </div>

      <div className="bg-white shadow rounded-lg overflow-hidden" style={{ height: '600px' }}>
        <MapContainer
          center={center}
          zoom={2}
          style={{ height: '100%', width: '100%' }}
        >
          <TileLayer
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
            url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          />
          {locations.map((location) => (
            <Marker
              key={location.licenseId}
              position={[location.latitude, location.longitude]}
            >
              <Popup>
                <div className="p-2">
                  <h3 className="font-semibold text-lg">{location.companyName}</h3>
                  <p className="text-sm text-gray-600">
                    License Type:{' '}
                    <span className={`font-semibold ${
                      location.licenseType === 'CTL' ? 'text-blue-600' : 'text-green-600'
                    }`}>
                      {location.licenseType}
                    </span>
                  </p>
                  <p className="text-sm text-gray-600">
                    Coordinates: {location.latitude.toFixed(4)}, {location.longitude.toFixed(4)}
                  </p>
                  <button
                    onClick={() => navigate(`/licenses/${location.licenseId}`)}
                    className="mt-2 text-sm text-indigo-600 hover:text-indigo-900 font-medium"
                  >
                    View License Details →
                  </button>
                </div>
              </Popup>
            </Marker>
          ))}
        </MapContainer>
      </div>

      <div className="mt-6 bg-white shadow rounded-lg p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4">Legend</h2>
        <div className="flex items-center space-x-6">
          <div className="flex items-center">
            <div className="w-3 h-3 bg-blue-600 rounded-full mr-2"></div>
            <span className="text-sm text-gray-700">CTL (Cellular Telecommunications License)</span>
          </div>
          <div className="flex items-center">
            <div className="w-3 h-3 bg-green-600 rounded-full mr-2"></div>
            <span className="text-sm text-gray-700">PRSL (Public Radio Station License)</span>
          </div>
        </div>
        <p className="mt-4 text-sm text-gray-500">
          Total locations: {locations.length}
        </p>
      </div>
    </div>
  );
};

export default MapView;
