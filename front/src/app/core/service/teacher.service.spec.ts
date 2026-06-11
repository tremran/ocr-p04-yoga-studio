import { TestBed } from '@angular/core/testing';
import {TeacherService} from './teacher.service';
import { RegisterRequest } from '../models/registerRequest.interface';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting, RequestMatch } from '@angular/common/http/testing';
import { LoginRequest } from '../models/loginRequest.interface';

describe('TeacherService', () => {
    let teacherService: TeacherService;
    let httpCtrl: HttpTestingController;
    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [
                TeacherService,
                provideHttpClient(),
                provideHttpClientTesting()
            ]
        });
        teacherService = TestBed.inject(TeacherService);
        httpCtrl = TestBed.inject(HttpTestingController);
    });

    describe('all', () => {
        const expectedRequest: RequestMatch = { method: "GET", url: "api/teacher" };
        it('should call the api', () => {
            teacherService.all().subscribe();
            httpCtrl.expectOne(expectedRequest);
        });
    });

    describe('detail', () => {
        const teacherId: string = "1";
        const expectedRequest: RequestMatch = { method: "GET", url: "api/teacher/1" };

        it('should call the api', () => {
            teacherService.detail(teacherId).subscribe();
            httpCtrl.expectOne(expectedRequest);
        });
    })
});