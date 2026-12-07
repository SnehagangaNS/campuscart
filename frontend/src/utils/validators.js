export const EMAIL_REGEX = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
export const PHONE_REGEX = /^(?:\+91[-\s]?)?[6-9]\d{9}$/;
export const STUDENT_ID_REGEX = /^[A-Z0-9]{6,15}$/;
export const PASSWORD_REGEX = /^(?=.*[A-Za-z])(?=.*\d).{8,72}$/;

export function validateRegisterForm(values) {
  const errors = {};
  if (!values.fullName || values.fullName.trim().length < 2) {
    errors.fullName = 'Full name must be at least 2 characters.';
  }
  if (!EMAIL_REGEX.test((values.email || '').trim())) {
    errors.email = 'Enter a valid college email address.';
  }
  if (!STUDENT_ID_REGEX.test((values.studentId || '').trim().toUpperCase())) {
    errors.studentId = 'Student ID / USN must be 6–15 uppercase letters or numbers.';
  }
  if (!values.department || !values.department.trim()) {
    errors.department = 'Department is required.';
  }
  const sem = Number(values.semester);
  if (!sem || sem < 1 || sem > 12) {
    errors.semester = 'Semester must be between 1 and 12.';
  }
  if (!PHONE_REGEX.test((values.phoneNumber || '').trim())) {
    errors.phoneNumber = 'Enter a valid 10-digit Indian mobile number.';
  }
  if (!PASSWORD_REGEX.test(values.password || '')) {
    errors.password = 'Password must be at least 8 characters with letters and numbers.';
  }
  if (values.password !== values.confirmPassword) {
    errors.confirmPassword = 'Passwords do not match.';
  }
  return errors;
}

export function validateProductForm(values) {
  const errors = {};
  if (!values.title || values.title.trim().length < 3) {
    errors.title = 'Product name must be at least 3 characters.';
  }
  if (!values.description || values.description.trim().length < 10) {
    errors.description = 'Description must be at least 10 characters.';
  }
  const price = Number(values.price);
  if (!price || price < 1) {
    errors.price = 'Price must be at least ₹1.';
  }
  if (values.originalPrice && Number(values.originalPrice) < price) {
    errors.originalPrice = 'Original price must be greater than or equal to selling price.';
  }
  if (!values.categoryId) {
    errors.categoryId = 'Please select a category.';
  }
  if (!values.condition) {
    errors.condition = 'Please select the product condition.';
  }
  return errors;
}
