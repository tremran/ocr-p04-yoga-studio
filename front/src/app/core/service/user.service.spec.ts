import { TestBed } from '@angular/core/testing';
import {UserService} from './user.service';
import { RegisterRequest } from '../models/registerRequest.interface';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting, RequestMatch } from '@angular/common/http/testing';
import { LoginRequest } from '../models/loginRequest.interface';

describe('UserService', () => {
    let userService: UserService;
    let httpCtrl: HttpTestingController;
    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [
                UserService,
                provideHttpClient(),
                provideHttpClientTesting()
            ]
        });
        userService = TestBed.inject(UserService);
        httpCtrl = TestBed.inject(HttpTestingController);
    });

    describe('register', () => {
        const userId: string = "1";
        const expectedRequest: RequestMatch = { method: "GET", url: "api/user/1" };
        it('should call the api', () => {
            userService.getById(userId).subscribe();
            httpCtrl.expectOne(expectedRequest);
        });
    });

    describe('delete', () => {
        const userId: string = "1";
        const expectedRequest: RequestMatch = { method: "DELETE", url: "api/user/1" };

        it('should call the api', () => {
            userService.delete(userId).subscribe();
            httpCtrl.expectOne(expectedRequest);
        });
    })
});