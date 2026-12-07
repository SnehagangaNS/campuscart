import { describe, expect, it } from 'vitest';
import { validateProductForm, validateRegisterForm } from '../utils/validators';

describe('Form Validators', () => {
  it('validates registration fields and rejects mismatched passwords', () => {
    const errors = validateRegisterForm({
      fullName: 'A',
      email: 'bad-email',
      studentId: '12',
      department: '',
      semester: '15',
      phoneNumber: '12345',
      password: 'abc',
      confirmPassword: 'xyz',
    });

    expect(errors.fullName).toBeDefined();
    expect(errors.email).toBeDefined();
    expect(errors.studentId).toBeDefined();
    expect(errors.department).toBeDefined();
    expect(errors.semester).toBeDefined();
    expect(errors.phoneNumber).toBeDefined();
    expect(errors.password).toBeDefined();
    expect(errors.confirmPassword).toBeDefined();
  });

  it('passes valid registration form', () => {
    const errors = validateRegisterForm({
      fullName: 'Aarav Sharma',
      email: 'aarav@campuscart.edu',
      studentId: '1CC23CS001',
      department: 'Computer Science',
      semester: '6',
      phoneNumber: '9876543210',
      password: 'Student@123',
      confirmPassword: 'Student@123',
    });

    expect(Object.keys(errors)).toHaveLength(0);
  });

  it('validates product price and originalPrice relationship', () => {
    const errors = validateProductForm({
      title: 'Scientific Calculator',
      description: 'Casio fx-991EX in clean condition.',
      price: '500',
      originalPrice: '300',
      categoryId: '2',
      condition: 'GOOD',
    });

    expect(errors.originalPrice).toBeDefined();
  });
});
