import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import '@testing-library/jest-dom';
import { UserCard } from './UserCard';
import type { User } from './types/users';

describe('UserCard', () => {
    const mockUser: User = {
        id: 1,
        name: 'John Doe',
        img: 'https://i.pravatar.cc/150?img=1',
        likes: ['coffee', 'tea']
    };
    
    it('renders user name', () => {
        render(<UserCard user={mockUser} />);
        expect(screen.getByText('John Doe')).toBeInTheDocument();
    });

    it('renders user avatar', () => {
        render(<UserCard user={mockUser} />);
        const img = screen.getByAltText('John Doe');
        expect(img).toHaveAttribute('src', 'https://i.pravatar.cc/150?img=1');
    });

    it('renders all drink tags', () => {
        render(<UserCard user={mockUser} />);
        expect(screen.getByText('coffee')).toBeInTheDocument();
        expect(screen.getByText('tea')).toBeInTheDocument();
    });

    it('renders correct number of tags', () => {
        render(<UserCard user={mockUser} />);
        const tags = screen.getAllByText(/coffee|tea/);
        expect(tags).toHaveLength(2);
    });

    it('handles user with no drinks', () => {
        const userNoDrinks = { ...mockUser, likes: [] };
        render(<UserCard user={userNoDrinks} />);
        expect(screen.queryByText(/coffee|tea/)).not.toBeInTheDocument();
    });
    });