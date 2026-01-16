import type { DrinkTypes } from "../../drinks/types/drinkTypes";

export interface User {
    id: number;
    name: string;
    img: string;
    likes: DrinkTypes[]; // Changed from DrinkTypes[] to string[] to match backend
}