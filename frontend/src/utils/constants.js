export const CAMPUS_NAME =
  import.meta.env.VITE_CAMPUS_NAME || 'Campus Cart Institute of Technology';

export const UPLOADS_BASE_URL =
  import.meta.env.VITE_UPLOADS_BASE_URL || '';

export const PRODUCT_CONDITIONS = [
  { value: 'NEW', label: 'New' },
  { value: 'LIKE_NEW', label: 'Like New' },
  { value: 'GOOD', label: 'Good' },
  { value: 'FAIR', label: 'Fair' },
];

export const SORT_OPTIONS = [
  { value: 'newest', label: 'Newest First' },
  { value: 'oldest', label: 'Oldest First' },
  { value: 'price_asc', label: 'Price: Low to High' },
  { value: 'price_desc', label: 'Price: High to Low' },
];

export const CAMPUS_MEETUP_SPOTS = [
  'Main Library Portico',
  'Student Activity Center (SAC)',
  'Academic Block A Lobby',
  'Central Canteen Courtyard',
  'Hostel Gate Security Desk',
];
